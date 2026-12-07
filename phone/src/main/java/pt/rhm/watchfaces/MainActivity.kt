package pt.rhm.watchfaces

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val WATCH_CAPABILITY = "rhm_watch_faces"
private const val PREFS_NAME = "rhm_watch_faces_preferences"
private const val PREF_SELECTED_NODE_ID = "selected_watch_node_id"
private const val PREF_SELECTED_WATCH_NAME = "selected_watch_name"
private const val PREF_SELECTED_WATCH_READY = "selected_watch_rhm_ready"
private const val PREF_FAVORITES = "favorite_face_ids"
private const val PREF_LAST_TRANSFER = "last_transfer_status"

private val RhmRed = Color(0xFFE50925)
private val RhmRedDark = Color(0xFF960819)
private val Ink = Color(0xFF07080B)
private val Panel = Color(0xFF15171C)
private val PanelRaised = Color(0xFF1D2026)
private val Muted = Color(0xFF9A9FAA)
private val Green = Color(0xFF32C878)
private val Gold = Color(0xFFD8B15D)

data class Face(
    val id: Int,
    val name: String,
    val category: String,
    val style: String,
    val premium: Boolean,
    val accent: Color,
    val previewRes: Int,
    val installable: Boolean = false,
    val assetKey: String = "",
    val validationToken: String = ""
)

data class WatchDevice(
    val id: String,
    val name: String,
    val nearby: Boolean,
    val rhmCompanionInstalled: Boolean
)

private val faces = listOf(
    Face(1, "Red Phantom", "Desporto", "Digital", true, RhmRed, R.drawable.preview_red_phantom, installable = BuildConfig.RED_PHANTOM_VALIDATION_TOKEN.isNotBlank(), assetKey = "redphantom", validationToken = BuildConfig.RED_PHANTOM_VALIDATION_TOKEN),
    Face(2, "Carbon Race", "Desporto", "Analógico", true, Color(0xFFE50925), R.drawable.preview_carbon_race, installable = BuildConfig.TOKEN_CARBONRACE.isNotBlank(), assetKey = "carbonrace", validationToken = BuildConfig.TOKEN_CARBONRACE),
    Face(3, "Royal Gold", "Luxo", "Analógico", true, Gold, R.drawable.preview_royal_gold, installable = BuildConfig.TOKEN_ROYALGOLD.isNotBlank(), assetKey = "royalgold", validationToken = BuildConfig.TOKEN_ROYALGOLD),
    Face(4, "Marine Blue", "Desporto", "Digital", false, Color(0xFF249CDE), R.drawable.preview_marine_blue, installable = BuildConfig.TOKEN_MARINEBLUE.isNotBlank(), assetKey = "marineblue", validationToken = BuildConfig.TOKEN_MARINEBLUE),
    Face(5, "Forest Green", "Militar", "Analógico", true, Color(0xFF63A66E), R.drawable.preview_forest_green, installable = BuildConfig.TOKEN_FORESTGREEN.isNotBlank(), assetKey = "forestgreen", validationToken = BuildConfig.TOKEN_FORESTGREEN),
    Face(6, "Titanium Pro", "Tecnologia", "Digital", true, Color(0xFFDCE3EB), R.drawable.preview_titanium_pro, installable = BuildConfig.TOKEN_TITANIUMPRO.isNotBlank(), assetKey = "titaniumpro", validationToken = BuildConfig.TOKEN_TITANIUMPRO),
    Face(7, "Pulse Runner", "Desporto", "Digital", false, Color(0xFFF04452), R.drawable.preview_pulse_runner, installable = BuildConfig.TOKEN_PULSERUNNER.isNotBlank(), assetKey = "pulserunner", validationToken = BuildConfig.TOKEN_PULSERUNNER),
    Face(8, "Midnight Classic", "Luxo", "Analógico", false, Color(0xFFBAC4D0), R.drawable.preview_midnight_classic, installable = BuildConfig.TOKEN_MIDNIGHTCLASSIC.isNotBlank(), assetKey = "midnightclassic", validationToken = BuildConfig.TOKEN_MIDNIGHTCLASSIC),
    Face(9, "Pure Time", "Minimal", "Digital", false, Color(0xFFE9EDF3), R.drawable.preview_pure_time, installable = BuildConfig.TOKEN_PURETIME.isNotBlank(), assetKey = "puretime", validationToken = BuildConfig.TOKEN_PURETIME),
    Face(10, "Mono Line", "Minimal", "Analógico", true, Color(0xFFC6CED8), R.drawable.preview_mono_line, installable = BuildConfig.TOKEN_MONOLINE.isNotBlank(), assetKey = "monoline", validationToken = BuildConfig.TOKEN_MONOLINE),
    Face(11, "Cyber Blue", "Tecnologia", "Digital", true, Color(0xFF2784F5), R.drawable.preview_cyber_blue, installable = BuildConfig.TOKEN_CYBERBLUE.isNotBlank(), assetKey = "cyberblue", validationToken = BuildConfig.TOKEN_CYBERBLUE),
    Face(12, "Aurora", "Premium", "Digital", false, Color(0xFF21A6A1), R.drawable.preview_aurora, installable = BuildConfig.TOKEN_AURORA.isNotBlank(), assetKey = "aurora", validationToken = BuildConfig.TOKEN_AURORA),
    Face(13, "Diamond Black", "Luxo", "Analógico", true, Color(0xFFE24B5B), R.drawable.preview_diamond_black, installable = BuildConfig.TOKEN_DIAMONDBLACK.isNotBlank(), assetKey = "diamondblack", validationToken = BuildConfig.TOKEN_DIAMONDBLACK),
    Face(14, "Field Ops", "Militar", "Digital", false, Color(0xFF9AA879), R.drawable.preview_field_ops, installable = BuildConfig.TOKEN_FIELDOPS.isNotBlank(), assetKey = "fieldops", validationToken = BuildConfig.TOKEN_FIELDOPS),
    Face(15, "Neon Grid", "Tecnologia", "Digital", true, Color(0xFF9B55F5), R.drawable.preview_neon_grid, installable = BuildConfig.TOKEN_NEONGRID.isNotBlank(), assetKey = "neongrid", validationToken = BuildConfig.TOKEN_NEONGRID),
    Face(16, "Tactical Pro", "Militar", "Digital", true, Color(0xFF8A9B63), R.drawable.preview_tactical_pro, installable = BuildConfig.TOKEN_TACTICALPRO.isNotBlank(), assetKey = "tacticalpro", validationToken = BuildConfig.TOKEN_TACTICALPRO)
)

private val categories = listOf(
    "Todos", "Digitais", "Analógicos", "Desporto", "Luxo", "Minimal", "Tecnologia", "Militar", "Premium"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RhmApp(this) }
    }
}

@Composable
fun RhmApp(activity: ComponentActivity) {
    val prefs = remember(activity) {
        activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    var page by remember { mutableStateOf("INICIO") }
    var selectedFace by remember { mutableStateOf<Face?>(null) }
    var category by remember { mutableStateOf("Todos") }
    var query by remember { mutableStateOf("") }
    var installing by remember { mutableStateOf(false) }
    var installMessage by remember { mutableStateOf<String?>(null) }
    var lastTransfer by remember { mutableStateOf(prefs.getString(PREF_LAST_TRANSFER, "Ainda não instalaste nenhum mostrador nesta versão.") ?: "") }
    var favorites by remember {
        mutableStateOf(
            prefs.getStringSet(PREF_FAVORITES, emptySet())
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet() ?: emptySet()
        )
    }
    var selectedNodeId by remember { mutableStateOf(prefs.getString(PREF_SELECTED_NODE_ID, null)) }
    var selectedWatchName by remember { mutableStateOf(prefs.getString(PREF_SELECTED_WATCH_NAME, null)) }
    var selectedWatchReady by remember { mutableStateOf(prefs.getBoolean(PREF_SELECTED_WATCH_READY, false)) }
    val scope = rememberCoroutineScope()

    val toggleFavorite: (Face) -> Unit = { face ->
        val updated = if (favorites.contains(face.id)) favorites - face.id else favorites + face.id
        favorites = updated
        prefs.edit().putStringSet(PREF_FAVORITES, updated.map { it.toString() }.toSet()).apply()
    }

    val filteredFaces = faces.filter { face ->
        val categoryMatches = when (category) {
            "Todos" -> true
            "Digitais" -> face.style == "Digital"
            "Analógicos" -> face.style == "Analógico"
            "Premium" -> face.premium
            else -> face.category == category
        }
        val favoritesMatches = page != "FAVORITOS" || favorites.contains(face.id)
        categoryMatches && favoritesMatches && face.name.contains(query, ignoreCase = true)
    }

    val startInstall: (Face) -> Unit = { face ->
        if (!face.installable) {
            installMessage = "Este mostrador ainda não foi validado e integrado nesta instalação. Executa a validação dos 16 pacotes e atualiza a app."
        } else if (selectedNodeId.isNullOrBlank()) {
            installMessage = "Seleciona primeiro o relógio em «Os meus relógios»."
        } else if (!selectedWatchReady) {
            installMessage = "A componente RHM precisa de estar instalada uma vez no relógio. Depois podes enviar os mostradores pela aplicação."
        } else {
            scope.launch {
                installing = true
                installMessage = "A preparar ${face.name} para $selectedWatchName…"
                try {
                    val result = withContext(Dispatchers.IO) {
                        WatchFaceTransfer.installFace(
                            activity,
                            selectedNodeId!!,
                            face.assetKey,
                            face.validationToken
                        )
                    }
                    installMessage = result
                    lastTransfer = result
                    prefs.edit().putString(PREF_LAST_TRANSFER, result).apply()
                } catch (error: Exception) {
                    val message = error.localizedMessage ?: "Não foi possível instalar o mostrador."
                    installMessage = message
                    lastTransfer = message
                    prefs.edit().putString(PREF_LAST_TRANSFER, message).apply()
                } finally {
                    installing = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = RhmRed,
            secondary = Gold,
            background = Ink,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (selectedFace != null) {
                        DetailScreen(
                            face = selectedFace!!,
                            favorite = favorites.contains(selectedFace!!.id),
                            selectedWatchName = selectedWatchName,
                            selectedWatchReady = selectedWatchReady,
                            installing = installing,
                            installMessage = installMessage,
                            onInstall = { startInstall(selectedFace!!) },
                            onBack = { selectedFace = null; installMessage = null },
                            onFavorite = toggleFavorite
                        )
                    } else {
                        when (page) {
                            "INICIO" -> HomeScreen(
                                selectedWatchName = selectedWatchName,
                                onNavigate = { page = it },
                                onOpenRedPhantom = { selectedFace = faces.first() }
                            )
                            "MOSTRADORES", "FAVORITOS" -> CatalogScreen(
                                page = page,
                                category = category,
                                query = query,
                                filteredFaces = filteredFaces,
                                favorites = favorites,
                                onQueryChange = { query = it },
                                onCategoryChange = { category = it },
                                onFavorite = toggleFavorite,
                                onOpenFace = { selectedFace = it }
                            )
                            "RELOGIOS" -> WatchDevicesScreen(
                                activity = activity,
                                selectedNodeId = selectedNodeId,
                                selectedWatchName = selectedWatchName,
                                onSelect = { device ->
                                    prefs.edit()
                                        .putString(PREF_SELECTED_NODE_ID, device.id)
                                        .putString(PREF_SELECTED_WATCH_NAME, device.name)
                                        .putBoolean(PREF_SELECTED_WATCH_READY, device.rhmCompanionInstalled)
                                        .apply()
                                    selectedNodeId = device.id
                                    selectedWatchName = device.name
                                    selectedWatchReady = device.rhmCompanionInstalled
                                }
                            )
                            "TRANSFERENCIAS" -> TransfersScreen(lastTransfer)
                            "PREMIUM" -> PremiumScreen()
                            "DEFINICOES" -> SettingsScreen()
                            "CONTA" -> AccountScreen(selectedWatchName)
                            else -> HomeScreen(selectedWatchName, { page = it }, { selectedFace = faces.first() })
                        }
                    }
                }
                if (selectedFace == null) {
                    RhmBottomBar(page = page, onNavigate = { page = it })
                }
            }
        }
    }
}

@Composable
private fun RhmBrand(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("RHM", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            Text("M", color = RhmRed, fontSize = 31.sp, fontWeight = FontWeight.Black)
        }
        Text("WATCH FACES", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
    }
}

@Composable
private fun HomeScreen(
    selectedWatchName: String?,
    onNavigate: (String) -> Unit,
    onOpenRedPhantom: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .background(Ink).padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            RhmBrand()
            Surface(color = PanelRaised, shape = CircleShape) {
                Row(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(if (selectedWatchName != null) Green else Muted, CircleShape))
                    Spacer(Modifier.width(7.dp))
                    Text(if (selectedWatchName != null) "Relógio ligado" else "Sem relógio", fontSize = 10.sp, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.fillMaxWidth().height(238.dp).clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF31070E), Color(0xFF16090E), Color(0xFF111318))))
                .clickable(onClick = onOpenRedPhantom)
        ) {
            Box(
                Modifier.align(Alignment.TopStart).padding(18.dp).width(78.dp).height(3.dp)
                    .background(RhmRed, RoundedCornerShape(4.dp))
            )
            Column(Modifier.align(Alignment.CenterStart).padding(start = 20.dp, end = 130.dp)) {
                Text("MOSTRADORES PREMIUM", color = Color(0xFFFF7B88), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(7.dp))
                Text("O teu relógio.\nO teu estilo.", color = Color.White, fontSize = 25.sp, lineHeight = 29.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("Designs exclusivos para Wear OS.", color = Color(0xFFCACBD1), fontSize = 12.sp)
                Spacer(Modifier.height(15.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(30.dp)).background(RhmRed).clickable(onClick = onOpenRedPhantom)
                        .padding(horizontal = 15.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Descobrir coleção", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
            Image(
                painter = painterResource(R.drawable.preview_red_phantom),
                contentDescription = "RHM Red Phantom",
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp).size(174.dp),
                contentScale = ContentScale.Fit
            )
            Box(
                Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 16.dp)
                    .size(10.dp).background(RhmRed, CircleShape)
            )
        }

        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Explora a RHM", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("${faces.size} designs", color = Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(12.dp))
        DashboardRow(
            firstTitle = "Mostradores", firstSubtitle = "Explorar coleção", firstIcon = "watch",
            secondTitle = "Os meus relógios", secondSubtitle = "Gerir dispositivos", secondIcon = "link",
            onFirst = { onNavigate("MOSTRADORES") }, onSecond = { onNavigate("RELOGIOS") }
        )
        DashboardRow(
            firstTitle = "Favoritos", firstSubtitle = "A tua seleção", firstIcon = "heart",
            secondTitle = "Transferências", secondSubtitle = "Histórico de instalação", secondIcon = "download",
            onFirst = { onNavigate("FAVORITOS") }, onSecond = { onNavigate("TRANSFERENCIAS") }
        )
        DashboardRow(
            firstTitle = "Premium", firstSubtitle = "Coleção exclusiva", firstIcon = "diamond",
            secondTitle = "Definições", secondSubtitle = "Preferências da app", secondIcon = "settings",
            onFirst = { onNavigate("PREMIUM") }, onSecond = { onNavigate("DEFINICOES") }
        )
        Spacer(Modifier.height(14.dp))
        if (selectedWatchName == null) {
            InfoBanner(
                title = "Adiciona o teu primeiro relógio",
                subtitle = "Emparelha-o na aplicação Galaxy Wearable ou equivalente e depois seleciona-o aqui.",
                icon = "watch",
                onClick = { onNavigate("RELOGIOS") }
            )
        } else {
            InfoBanner(
                title = "Destino de instalação",
                subtitle = selectedWatchName,
                icon = "check",
                onClick = { onNavigate("RELOGIOS") }
            )
        }
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun DashboardRow(
    firstTitle: String,
    firstSubtitle: String,
    firstIcon: String,
    secondTitle: String,
    secondSubtitle: String,
    secondIcon: String,
    onFirst: () -> Unit,
    onSecond: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DashboardTile(firstTitle, firstSubtitle, firstIcon, Modifier.weight(1f), onFirst)
        DashboardTile(secondTitle, secondSubtitle, secondIcon, Modifier.weight(1f), onSecond)
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun DashboardTile(title: String, subtitle: String, icon: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(19.dp))
            .background(Brush.linearGradient(listOf(PanelRaised, Panel)))
            .border(1.dp, Color(0xFF30333A), RoundedCornerShape(19.dp))
            .clickable(onClick = onClick).padding(13.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (icon) {
            "watch" -> Icon(Icons.Default.Watch, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            "link" -> Icon(Icons.Default.Bluetooth, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            "heart" -> Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            "download" -> Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            "diamond" -> Text("◇", color = Color.White, fontSize = 35.sp, fontWeight = FontWeight.Light)
            else -> Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(9.dp))
        Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(subtitle, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun InfoBanner(title: String, subtitle: String, icon: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
            .background(Color(0xFF21161A)).border(1.dp, Color(0xFF55232C), RoundedCornerShape(17.dp))
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (icon == "check") "✓" else "⌚", color = if (icon == "check") Green else RhmRed, fontSize = 25.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color(0xFFC5BFC1), fontSize = 10.sp)
        }
        Text("›", color = Color.White, fontSize = 24.sp)
    }
}

@Composable
private fun CatalogScreen(
    page: String,
    category: String,
    query: String,
    filteredFaces: List<Face>,
    favorites: Set<Int>,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onFavorite: (Face) -> Unit,
    onOpenFace: (Face) -> Unit
) {
    Column(Modifier.fillMaxSize().background(Ink).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(if (page == "FAVORITOS") "Favoritos" else "Mostradores", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (page == "FAVORITOS") "Os teus designs guardados" else "Encontra o mostrador ideal", color = Muted, fontSize = 12.sp)
            }
            Surface(color = PanelRaised, shape = CircleShape) {
                Text("${filteredFaces.size}", modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Pesquisar mostradores…", color = Muted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Limpar pesquisa")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = RhmRed,
                unfocusedBorderColor = Color(0xFF41444C),
                cursorColor = RhmRed
            )
        )
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            categories.forEach { option ->
                val selected = category == option
                FilterChip(
                    selected = selected,
                    onClick = { onCategoryChange(option) },
                    label = { Text(option, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RhmRed,
                        selectedLabelColor = Color.White,
                        containerColor = Panel,
                        labelColor = Color(0xFFD1D4DB)
                    ),
                    border = BorderStroke(1.dp, if (selected) RhmRed else Color(0xFF41444C))
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (page == "FAVORITOS") "A tua coleção" else "Coleção RHM", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("${faces.size} designs", color = Muted, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredFaces, key = { it.id }) { face ->
                FaceGridCard(
                    face = face,
                    favorite = favorites.contains(face.id),
                    onFavorite = { onFavorite(face) },
                    onClick = { onOpenFace(face) }
                )
            }
        }
    }
}

@Composable
private fun FaceGridCard(face: Face, favorite: Boolean, onFavorite: () -> Unit, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF20232A), Panel)))
            .border(1.dp, if (face.id == 1) Color(0xFF9F2333) else Color(0xFF2D3038), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick).padding(10.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(164.dp), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(face.previewRes),
                contentDescription = face.name,
                modifier = Modifier.fillMaxHeight().aspectRatio(1f).padding(1.dp),
                contentScale = ContentScale.Fit
            )
            if (face.id == 1) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart),
                    color = RhmRed,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("RHM", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
            }
            IconButton(onClick = onFavorite, modifier = Modifier.align(Alignment.TopEnd).size(30.dp)) {
                Icon(
                    if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (favorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                    tint = if (favorite) RhmRed else Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(face.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${face.category} · ${face.style}", color = Muted, fontSize = 10.sp, maxLines = 1)
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (face.premium) "◆ PREMIUM" else "GRATUITO", color = if (face.premium) face.accent else Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            if (face.installable) {
                Text("INSTALAR", color = Green, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            } else {
                Text("EM BREVE", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DetailScreen(
    face: Face,
    favorite: Boolean,
    selectedWatchName: String?,
    selectedWatchReady: Boolean,
    installing: Boolean,
    installMessage: String?,
    onInstall: () -> Unit,
    onBack: () -> Unit,
    onFavorite: (Face) -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White) }
            Text("Detalhes do Mostrador", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { onFavorite(face) }) {
                Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Favorito", tint = RhmRed)
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.fillMaxWidth().height(292.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(300.dp).background(Brush.radialGradient(listOf(Color(0x663B1018), Color.Transparent)), CircleShape))
            Image(
                painter = painterResource(face.previewRes),
                contentDescription = "Pré-visualização ampliada de ${face.name}",
                modifier = Modifier.size(282.dp),
                contentScale = ContentScale.Fit
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(face.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("${face.category} · ${face.style}", color = Muted, fontSize = 12.sp)
            }
            Surface(color = if (face.premium) Color(0xFF52111D) else Color(0xFF173B2C), shape = RoundedCornerShape(24.dp)) {
                Text(
                    if (face.premium) "◆ Premium" else "Gratuito",
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    color = if (face.premium) Color(0xFFFFA6B0) else Green,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            when (face.id) {
                1 -> "Design desportivo e moderno, com contraste elevado e identidade RHM."
                2 -> "Cronógrafo inspirado no automobilismo, com mostradores secundários e acentos vermelhos."
                3 -> "Elegância clássica com acabamento dourado e leitura analógica."
                4 -> "Mostrador digital com tons marinhos e acentos azulados."
                5 -> "Estética de campo com marcadores verdes e leitura analógica."
                6 -> "Visual tecnológico com indicadores de atividade e contraste em titânio."
                else -> "Um design RHM criado para combinar personalidade e legibilidade no pulso."
            },
            color = Color(0xFFC4C7CE),
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeaturePill("Hora", "◷", Modifier.weight(1f))
                FeaturePill("Data", "▦", Modifier.weight(1f))
                FeaturePill("Meteorologia", "☼", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeaturePill("Batimentos", "♥", Modifier.weight(1f))
                FeaturePill("Passos", "♟", Modifier.weight(1f))
                FeaturePill("Bateria", "▣", Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onInstall,
            enabled = face.installable && selectedWatchReady && !installing,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RhmRed,
                disabledContainerColor = Color(0xFF3B2025),
                disabledContentColor = Color(0xFFB7A7AA)
            )
        ) {
            if (installing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("A enviar para o relógio…", fontWeight = FontWeight.Bold)
            } else {
                Text(if (face.installable) "⌚  Enviar para o Relógio" else "Disponível em breve", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        if (!face.installable) {
            Spacer(Modifier.height(9.dp))
            Text("Este mostrador fica disponível para envio depois de o respetivo APK WFF ser validado e integrado na app.", color = Muted, fontSize = 10.sp)
        } else if (selectedWatchName.isNullOrBlank()) {
            Spacer(Modifier.height(9.dp))
            Text("Seleciona primeiro o teu relógio em «Os meus Relógios».", color = Color(0xFFFFC46B), fontSize = 11.sp)
        } else if (!selectedWatchReady) {
            Spacer(Modifier.height(9.dp))
            Text("Instala a componente RHM uma vez no relógio. Depois podes enviar os mostradores pela aplicação.", color = Color(0xFFFFC46B), fontSize = 11.sp)
        } else {
            Spacer(Modifier.height(9.dp))
            Text("Destino: $selectedWatchName", color = Muted, fontSize = 11.sp)
        }
        installMessage?.let { message ->
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (message.startsWith("Instalado")) Color(0xFF173A2D) else Color(0xFF2A2528),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text(message, modifier = Modifier.padding(13.dp), color = Color.White, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun FeaturePill(label: String, symbol: String, modifier: Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(24.dp)).background(PanelRaised).padding(horizontal = 9.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(symbol, color = RhmRed, fontSize = 12.sp)
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun WatchDevicesScreen(
    activity: ComponentActivity,
    selectedNodeId: String?,
    selectedWatchName: String?,
    onSelect: (WatchDevice) -> Unit
) {
    var devices by remember { mutableStateOf<List<WatchDevice>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var refreshed by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshed) {
        loading = true
        errorMessage = null
        Wearable.getNodeClient(activity).connectedNodes
            .addOnSuccessListener { connectedNodes ->
                Wearable.getCapabilityClient(activity)
                    .getCapability(WATCH_CAPABILITY, CapabilityClient.FILTER_REACHABLE)
                    .addOnSuccessListener { capabilityInfo ->
                        val readyIds = capabilityInfo.nodes.map { it.id }.toSet()
                        devices = connectedNodes.map { node: Node ->
                            WatchDevice(
                                id = node.id,
                                name = node.displayName.ifBlank { "Relógio Wear OS" },
                                nearby = node.isNearby,
                                rhmCompanionInstalled = readyIds.contains(node.id)
                            )
                        }.sortedBy { it.name.lowercase() }
                        loading = false
                    }
                    .addOnFailureListener { error ->
                        devices = connectedNodes.map { node: Node ->
                            WatchDevice(node.id, node.displayName.ifBlank { "Relógio Wear OS" }, node.isNearby, false)
                        }
                        loading = false
                        errorMessage = error.localizedMessage ?: "Não foi possível consultar a componente RHM."
                    }
            }
            .addOnFailureListener { error ->
                devices = emptyList()
                loading = false
                errorMessage = error.localizedMessage ?: "Não foi possível procurar relógios emparelhados."
            }
    }

    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Os meus Relógios", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("Escolhe o destino dos teus mostradores", color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = { refreshed++ }, enabled = !loading) {
                Icon(Icons.Default.Refresh, contentDescription = "Atualizar lista", tint = RhmRed)
            }
        }
        Spacer(Modifier.height(17.dp))
        if (selectedWatchName != null) {
            SelectedWatchCard(selectedWatchName, true)
            Spacer(Modifier.height(14.dp))
        }
        Text("Relógios emparelhados", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        when {
            loading -> Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RhmRed)
            }
            devices.isEmpty() -> Surface(color = Panel, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⌚", fontSize = 42.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Ainda não encontrámos relógios", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Emparelha o relógio pela Galaxy Wearable ou pela aplicação do fabricante. Depois regressa aqui e toca em procurar.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    errorMessage?.let {
                        Spacer(Modifier.height(7.dp))
                        Text(it, color = Color(0xFFFF8B96), fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { refreshed++ }, colors = ButtonDefaults.buttonColors(containerColor = RhmRed)) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(7.dp))
                        Text("Procurar relógios")
                    }
                }
            }
            else -> {
                devices.forEach { device ->
                    val selected = device.id == selectedNodeId
                    DeviceCard(
                        device = device,
                        selected = selected,
                        onClick = { onSelect(device) }
                    )
                    Spacer(Modifier.height(9.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            color = Color(0xFF21171A),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(15.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = RhmRed)
                    Spacer(Modifier.width(8.dp))
                    Text("Como adicionar um relógio", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    "1. Emparelha-o primeiro na aplicação Galaxy Wearable ou equivalente.\n2. Instala a componente RHM no relógio uma única vez durante a configuração inicial.\n3. Toca em Procurar e seleciona-o. A partir daí, os mostradores compatíveis são enviados diretamente pela RHM WATCH FACES.",
                    color = Color(0xFFC7C1C4),
                    fontSize = 10.sp,
                    lineHeight = 16.sp
                )
            }
        }
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun SelectedWatchCard(name: String, selected: Boolean) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF2A1017), PanelRaised)))
            .border(1.dp, Color(0xFF702333), RoundedCornerShape(22.dp))
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.preview_red_phantom),
            contentDescription = "Relógio selecionado",
            modifier = Modifier.size(86.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text("RELÓGIO SELECIONADO", color = Color(0xFFFF8793), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).background(Green, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text("Destino da instalação", color = Color(0xFFD1D2D7), fontSize = 10.sp)
            }
        }
        Icon(Icons.Default.CheckCircle, contentDescription = "Selecionado", tint = Green)
    }
}

@Composable
private fun DeviceCard(device: WatchDevice, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(if (selected) Color(0xFF24141A) else Panel)
            .border(1.dp, if (selected) RhmRed else Color(0xFF30333B), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(if (selected) R.drawable.preview_red_phantom else R.drawable.preview_titanium_pro),
            contentDescription = null,
            modifier = Modifier.size(76.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(device.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Wear OS · ${if (device.nearby) "Próximo" else "Ligado à rede"}", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(5.dp))
            Text(
                if (device.rhmCompanionInstalled) "● RHM pronta para instalar mostradores" else "○ Falta a componente RHM no relógio",
                color = if (device.rhmCompanionInstalled) Green else Color(0xFFFFC46B),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (selected) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Relógio selecionado", tint = RhmRed)
        } else {
            Text("Selecionar", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TransfersScreen(lastTransfer: String) {
    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("Transferências", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("Histórico de instalação dos teus mostradores", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Surface(color = Panel, shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = RhmRed)
                    Spacer(Modifier.width(9.dp))
                    Text("Última operação", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(11.dp))
                Text(lastTransfer, color = Color(0xFFD2D5DB), fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.height(13.dp))
        InfoBanner(
            title = "A instalação é feita a partir do telemóvel",
            subtitle = "Seleciona um relógio em Os meus Relógios e instala os mostradores disponíveis no catálogo.",
            icon = "check",
            onClick = {}
        )
    }
}

@Composable
private fun PremiumScreen() {
    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(18.dp)) {
        RhmBrand()
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF4A111E), Color(0xFF171014), Panel)))
                .padding(22.dp)
        ) {
            Column {
                Text("◆ RHM PREMIUM", color = Color(0xFFFFA7B0), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(9.dp))
                Text("O teu estilo.\nSem limites.", color = Color.White, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(10.dp))
                Text("Acesso a coleções exclusivas e designs premium.", color = Color(0xFFD5C7CB), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        listOf("Coleções exclusivas RHM", "Novos mostradores premium", "Pré-visualização antes de instalar", "Favoritos e biblioteca pessoal").forEach {
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green)
                Spacer(Modifier.width(10.dp))
                Text(it, color = Color.White, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
            Text(
                "As compras Premium e a subscrição ainda estão em desenvolvimento. Nenhum pagamento será cobrado nesta versão de teste.",
                modifier = Modifier.padding(14.dp),
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun AccountScreen(selectedWatchName: String?) {
    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("A tua conta", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("RHM WATCH FACES", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Surface(color = Panel, shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Conta RHM", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("O catálogo continua livre. Uma conta será necessária para compras Premium.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Relógio de destino", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(selectedWatchName ?: "Nenhum relógio selecionado", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Text("Conta e autenticação serão ligadas antes da publicação comercial.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SettingsScreen() {
    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("Definições", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("Personaliza a tua experiência RHM", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        SettingsRow("Idioma", "Português (Portugal)", "PT")
        SettingsRow("Tema", "Preto · Vermelho · Branco", "◐")
        SettingsRow("Compatibilidade", "Wear OS 6 ou superior para Watch Face Push", "⌚")
        SettingsRow("Versão", "RHM WATCH FACES 0.6.0", "0.6")
        Spacer(Modifier.height(14.dp))
        Text(
            "O emparelhamento inicial é gerido pela aplicação do fabricante. A RHM WATCH FACES deteta os relógios emparelhados e gere os mostradores compatíveis.",
            color = Muted,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun SettingsRow(title: String, value: String, icon: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp).clip(RoundedCornerShape(14.dp))
            .background(Panel).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, color = RhmRed, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(value, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun RhmBottomBar(page: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        Triple("INICIO", "Início", Icons.Default.Home),
        Triple("MOSTRADORES", "Mostradores", Icons.Default.Watch),
        Triple("RELOGIOS", "Relógios", Icons.Default.Bluetooth),
        Triple("CONTA", "Conta", Icons.Default.Person)
    )
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF111318))
            .navigationBarsPadding().padding(horizontal = 5.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (target, label, icon) ->
            val selected = page == target || (target == "MOSTRADORES" && page == "FAVORITOS")
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                    .clickable { onNavigate(target) }.padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = label, tint = if (selected) RhmRed else Muted, modifier = Modifier.size(20.dp))
                Text(label, color = if (selected) Color.White else Muted, fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
            }
        }
    }
}
