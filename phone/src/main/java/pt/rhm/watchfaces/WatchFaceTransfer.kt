package pt.rhm.watchfaces

import android.content.Context
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Transfers a validated Watch Face Push APK to the selected Wear OS companion app.
 *
 * The phone only transports the APK and validation token. The watch-side app
 * performs the Watch Face Push operation on the watch itself.
 */
object WatchFaceTransfer {
    const val WATCH_CAPABILITY = "rhm_watch_faces"
    const val CHANNEL_PATH = "/rhm/watchfacepush/install"
    const val PREPARE_PATH = "/rhm/watchfacepush/prepare"
    private const val PROTOCOL_MAGIC = "RHM_WFP_1"
    private const val MAX_APK_BYTES = 16L * 1024L * 1024L
    private const val TIMEOUT_SECONDS = 90L

    fun installFace(
        context: Context,
        selectedNodeId: String,
        faceId: String,
        validationToken: String
    ): String {
        require(selectedNodeId.isNotBlank()) {
            "Seleciona primeiro o relógio no separador Relógios."
        }
        require(faceId.matches(Regex("[a-z0-9]+"))) {
            "Identificador do mostrador inválido."
        }
        require(validationToken.isNotBlank()) {
            "Este mostrador ainda não tem token de validação. Valida o respetivo APK e volta a compilar a app."
        }

        val capability = Tasks.await(
            Wearable.getCapabilityClient(context)
                .getCapability(WATCH_CAPABILITY, CapabilityClient.FILTER_REACHABLE),
            TIMEOUT_SECONDS,
            TimeUnit.SECONDS
        )
        val targetNode = capability.nodes.firstOrNull { it.id == selectedNodeId }
            ?: throw IOException("O relógio selecionado não está acessível ou a componente RHM não está instalada.")

        val assetPath = "watchfaces/${faceId}-release.apk"
        val apkBytes = context.assets.open(assetPath).use { it.readBytes() }
        require(apkBytes.isNotEmpty() && apkBytes.size.toLong() <= MAX_APK_BYTES) {
            "O APK $faceId está vazio ou excede o limite de transferência."
        }

        // Notify the Wear OS companion that an install flow is starting.
        // The APK itself is sent afterwards through ChannelClient because it is a file payload.
        Tasks.await(
            Wearable.getMessageClient(context).sendMessage(
                targetNode.id,
                PREPARE_PATH,
                faceId.toByteArray(Charsets.UTF_8)
            ),
            TIMEOUT_SECONDS,
            TimeUnit.SECONDS
        )

        val channelClient = Wearable.getChannelClient(context)
        val channel = Tasks.await(
            channelClient.openChannel(targetNode.id, CHANNEL_PATH),
            TIMEOUT_SECONDS,
            TimeUnit.SECONDS
        )

        try {
            // Open both directions before sending, so the watch can return its install result.
            val input = Tasks.await(
                channelClient.getInputStream(channel),
                TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )
            val output = Tasks.await(
                channelClient.getOutputStream(channel),
                TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )

            DataOutputStream(BufferedOutputStream(output)).use { request ->
                request.writeUTF(PROTOCOL_MAGIC)
                request.writeUTF(faceId)
                request.writeUTF(validationToken)
                request.writeLong(apkBytes.size.toLong())
                request.write(apkBytes)
                request.flush()
            }

            val response = DataInputStream(BufferedInputStream(input)).use { reply ->
                val status = reply.readUTF()
                val message = reply.readUTF()
                status to message
            }

            if (response.first != "OK") {
                throw IOException(response.second)
            }

            return response.second
        } finally {
            try {
                Tasks.await(channelClient.close(channel), TIMEOUT_SECONDS, TimeUnit.SECONDS)
            } catch (_: Exception) {
                // A completed or remotely closed channel does not invalidate a successful install response.
            }
        }
    }
}
