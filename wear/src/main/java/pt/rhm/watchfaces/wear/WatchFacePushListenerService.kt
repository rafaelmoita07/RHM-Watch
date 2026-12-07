package pt.rhm.watchfaces.wear

import android.os.ParcelFileDescriptor
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.ChannelClient
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.MessageEvent
import android.util.Log
import androidx.wear.watchfacepush.WatchFacePushManagerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import com.google.android.gms.wearable.WearableListenerService

private const val CHANNEL_PATH = "/rhm/watchfacepush/install"
private const val PREPARE_PATH = "/rhm/watchfacepush/prepare"
private const val PROTOCOL_MAGIC = "RHM_WFP_1"
private const val TAG = "RHMWatchFacePush"
private const val MAX_APK_BYTES = 16L * 1024L * 1024L
private const val TIMEOUT_SECONDS = 90L
private val SUPPORTED_FACE_IDS = setOf(
    "redphantom", "carbonrace", "royalgold", "marineblue", "forestgreen",
    "titaniumpro", "pulserunner", "midnightclassic", "puretime", "monoline",
    "cyberblue", "aurora", "diamondblack", "fieldops", "neongrid", "tacticalpro"
)

class WatchFacePushListenerService : WearableListenerService() {

    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        if (messageEvent.path == PREPARE_PATH) {
            val faceId = messageEvent.data.toString(Charsets.UTF_8)
            if (faceId in SUPPORTED_FACE_IDS) {
                Log.i(TAG, "Pedido de instalação do mostrador $faceId recebido do telemóvel.")
            } else {
                Log.w(TAG, "Pedido de instalação desconhecido recebido: $faceId")
            }
        }
    }

    override fun onChannelOpened(channel: ChannelClient.Channel) {
        super.onChannelOpened(channel)

        if (channel.path != CHANNEL_PATH) {
            runCatching {
                Tasks.await(
                    Wearable.getChannelClient(this).close(channel),
                    TIMEOUT_SECONDS,
                    TimeUnit.SECONDS
                )
            }
            return
        }

        // WearableListenerService callbacks run on a background looper.
        // Keep this channel alive while the small watch-face package is received and installed.
        runBlocking(Dispatchers.IO) {
            handleInstallChannel(channel)
        }
    }

    private suspend fun handleInstallChannel(channel: ChannelClient.Channel) {
        val channelClient = Wearable.getChannelClient(this)
        var inputStream: java.io.InputStream? = null
        var outputStream: java.io.OutputStream? = null
        var reply: DataOutputStream? = null
        var apkFile: File? = null

        try {
            val channelInput = Tasks.await(
                channelClient.getInputStream(channel),
                TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )
            inputStream = channelInput
            val channelOutput = Tasks.await(
                channelClient.getOutputStream(channel),
                TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )
            outputStream = channelOutput

            val request = DataInputStream(BufferedInputStream(channelInput))
            val replyStream = DataOutputStream(BufferedOutputStream(channelOutput))
            reply = replyStream

            val magic = request.readUTF()
            require(magic == PROTOCOL_MAGIC) { "Protocolo de transferência RHM desconhecido." }

            val faceId = request.readUTF()
            require(faceId in SUPPORTED_FACE_IDS) { "Este mostrador não é suportado por esta versão da componente RHM." }

            val validationToken = request.readUTF()
            require(validationToken.isNotBlank()) { "Token de validação em falta." }

            val apkSize = request.readLong()
            require(apkSize in 1..MAX_APK_BYTES) { "Tamanho do APK inválido." }

            apkFile = File(cacheDir, "rhm_${faceId}_${System.currentTimeMillis()}.apk")
            FileOutputStream(apkFile).use { fileOutput ->
                val buffer = ByteArray(8192)
                var remaining = apkSize

                while (remaining > 0) {
                    val read = request.read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
                    if (read < 0) throw IOException("A transferência do APK terminou inesperadamente.")
                    fileOutput.write(buffer, 0, read)
                    remaining -= read
                }
                fileOutput.flush()
            }

            val manager = WatchFacePushManagerFactory.createWatchFacePushManager(this)
            val installed = manager.listWatchFaces().installedWatchFaceDetails
            val existingSlot = installed.firstOrNull()

            val details = ParcelFileDescriptor.open(
                apkFile,
                ParcelFileDescriptor.MODE_READ_ONLY
            ).use { apkDescriptor ->
                if (existingSlot == null) {
                    manager.addWatchFace(apkDescriptor, validationToken)
                } else {
                    manager.updateWatchFace(existingSlot.slotId, apkDescriptor, validationToken)
                }
            }

            replyStream.writeUTF("OK")
            replyStream.writeUTF(
                "Instalado: ${details.packageName} (versão ${details.versionCode}). Abre o seletor de mostradores do relógio para o ativar."
            )
            replyStream.flush()
        } catch (error: Exception) {
            runCatching {
                reply?.writeUTF("ERROR")
                reply?.writeUTF(error.localizedMessage ?: "Falha ao instalar o mostrador no relógio.")
                reply?.flush()
            }
        } finally {
            runCatching { inputStream?.close() }
            runCatching { outputStream?.close() }
            runCatching { apkFile?.delete() }
            runCatching {
                Tasks.await(
                    channelClient.close(channel),
                    TIMEOUT_SECONDS,
                    TimeUnit.SECONDS
                )
            }
        }
    }
}
