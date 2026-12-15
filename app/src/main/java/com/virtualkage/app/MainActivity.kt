package com.virtualkage.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.virtualkage.app.apps.LaunchableApp
import com.virtualkage.app.apps.LauncherRepository
import com.virtualkage.app.browser.BrowserWindow
import com.virtualkage.app.files.VirtualFileStore
import com.virtualkage.app.settings.SettingsWindow
import com.virtualkage.app.core.data.DatabaseProvider
import com.virtualkage.app.core.data.entity.ImportedAppEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private object VirtualKageConfig {
    const val APP_NAME = "VirtualKage"
    val Pink = Color(0xFFF0A9D0)
    val LightPink = Color(0xFFFFD9EC)
    val Black = Color(0xFF101014)
    val Panel = Color(0xFF1B1920)
    val White = Color(0xFFF8F5F8)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VirtualKageApp(
                openApp = { app ->
                    packageManager.getLaunchIntentForPackage(app.packageName)?.let(::startActivity)
                },
                apps = { LauncherRepository(this).loadLaunchableApps() }
            )
        }
    }
}

@Composable
private fun VirtualKageApp(
    openApp: (LaunchableApp) -> Unit,
    apps: suspend () -> List<LaunchableApp>
) {
    val scope = rememberCoroutineScope()
    var startOpen by remember { mutableStateOf(false) }
    var window by remember { mutableStateOf("Área de trabalho") }
    var appList by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val importedDao = remember { DatabaseProvider.get(context).importedAppDao() }
    val importedEntities by importedDao.observeAll().collectAsState(initial = emptyList())
    val uiPrefs = remember { context.getSharedPreferences("virtualkage_ui", 0) }
    val importedApps = importedEntities.map { LaunchableApp(it.label, it.packageName, false) }
    var loadingApps by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var time by remember { mutableStateOf(clock()) }
    var wallpaper by remember { mutableIntStateOf(uiPrefs.getInt("wallpaper", 0).coerceIn(0, 5)) }
    val wallpapers = listOf(
        listOf(Color(0xFF211522), Color(0xFF8E4775), Color(0xFF100F14)),
        listOf(Color(0xFF35172B), Color(0xFFB95F91), Color(0xFF151018)),
        listOf(Color(0xFF24202B), Color(0xFF6C526B), Color(0xFF101014)),
        listOf(Color(0xFF17171D), Color(0xFF51404F), Color(0xFF101014)),
        listOf(Color(0xFF2D1A29), Color(0xFF965C80), Color(0xFF121016)),
        listOf(Color(0xFF191821), Color(0xFFAA83A0), Color(0xFF111015))
    )
    LaunchedEffect(Unit) { while (true) { time = clock(); delay(15_000) } }
    BackHandler(enabled = window != "Área de trabalho" || startOpen) {
        if (startOpen) startOpen = false else window = "Área de trabalho"
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = VirtualKageConfig.Pink,
        onPrimary = VirtualKageConfig.Black,
        secondary = VirtualKageConfig.LightPink,
        background = VirtualKageConfig.Black,
        surface = VirtualKageConfig.Panel,
        onSurface = VirtualKageConfig.White
    )) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Brush.linearGradient(wallpapers[wallpaper]))) {
            val wide = maxWidth >= 650.dp
            if (window == "Área de trabalho") {
                Row(Modifier.fillMaxSize().padding(bottom = 62.dp)) {
                    if (wide) {
                        Column(
                            Modifier.width(190.dp).fillMaxHeight().padding(12.dp)
                                .clip(RoundedCornerShape(22.dp)).background(Color(0xD9151219)).padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BrandMark()
                            Text("VirtualKage", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            HorizontalDivider(color = VirtualKageConfig.Pink.copy(alpha = .35f))
                            NavItem("Área de trabalho", "⌂") { window = "Área de trabalho" }
                            NavItem("Arquivos", "▤") { window = "Arquivos" }
                            NavItem("Navegador", "◎") { window = "Navegador" }
                            NavItem("Aplicativos", "▦") { window = "Aplicativos"; loadingApps = true }
                            NavItem("Configurações", "⚙") { window = "Configurações" }
                            Spacer(Modifier.weight(1f))
                            Text("Ambiente Android", color = VirtualKageConfig.LightPink, fontSize = 11.sp)
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 16.dp, vertical = 18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Olá!", color = VirtualKageConfig.LightPink, fontSize = 13.sp)
                                Text("Seu espaço de trabalho", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            }
                            BrandMark(compact = true)
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("Acesso rápido", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        val columns = if (wide) 4 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val items = listOf(
                                Triple("▤", "Arquivos", "Organize seu disco C:"),
                                Triple("◎", "Navegador", "Explore a web"),
                                Triple("▦", "Aplicativos", "Seus apps instalados"),
                                Triple("⚙", "Configurações", "Personalize o ambiente")
                            )
                            items.chunked(columns).forEach { rowItems ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    rowItems.forEach { item ->
                                        Surface(
                                            modifier = Modifier.weight(1f).height(112.dp).clickable {
                                                window = item.second
                                                if (item.second == "Aplicativos") loadingApps = true
                                            },
                                            shape = RoundedCornerShape(18.dp), color = Color(0xD91A171F),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, VirtualKageConfig.Pink.copy(alpha = .24f))
                                        ) {
                                            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                                Text(item.first, color = VirtualKageConfig.Pink, fontSize = 25.sp)
                                                Column {
                                                    Text(item.second, color = Color.White, fontWeight = FontWeight.SemiBold)
                                                    Text(item.third, color = Color.LightGray, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                    if (rowItems.size < columns) repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                        if (importedApps.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text("Meus aplicativos", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            LazyColumn(Modifier.heightIn(max = 150.dp)) {
                                items(importedApps) { app ->
                                    Row(Modifier.fillMaxWidth().clickable { openApp(app) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("▣", color = VirtualKageConfig.Pink, fontSize = 20.sp)
                                        Spacer(Modifier.width(10.dp))
                                        Text(app.label, color = Color.White, modifier = Modifier.weight(1f).clickable { openApp(app) })
                                        TextButton(onClick = { scope.launch { importedDao.remove(app.packageName) } }) { Text("Desafixar") }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xC91A171F), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("VirtualKage Desktop", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Uma experiência de desktop dentro do Android.", color = Color.LightGray, fontSize = 12.sp)
                                Text("Use a barra inferior para abrir o menu iniciar e alternar entre ferramentas.", color = VirtualKageConfig.LightPink, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxSize().padding(if (wide) 18.dp else 8.dp),
                    shape = RoundedCornerShape(22.dp), color = Color(0xF21B1920), shadowElevation = 14.dp
                ) {
                    Column(Modifier.fillMaxSize().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(window, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.weight(1f))
                            Text("⌂", color = VirtualKageConfig.Pink, modifier = Modifier.clickable { window = "Área de trabalho" }.padding(8.dp))
                            Text("×", color = VirtualKageConfig.Pink, modifier = Modifier.clickable { window = "Área de trabalho" }.padding(8.dp))
                        }
                        HorizontalDivider(color = VirtualKageConfig.Pink.copy(alpha = .3f))
                        Spacer(Modifier.height(12.dp))
                        when (window) {
                            "Navegador" -> BrowserWindow()
                            "Configurações" -> SettingsWindow(
                                wallpaper = wallpaper,
                                onWallpaperChange = { wallpaper = it; uiPrefs.edit().putInt("wallpaper", it).apply() }
                            )
                            "Arquivos" -> FileWindow()
                            "Aplicativos" -> {
                                LaunchedEffect(window) { if (loadingApps) { appList = apps(); loadingApps = false } }
                                OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Buscar aplicativo instalado") }, singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                Text("Somente aplicativos instalados com ícone de inicialização.", color = Color.LightGray, fontSize = 11.sp)
                                if (loadingApps) CircularProgressIndicator(color = VirtualKageConfig.Pink)
                                LazyColumn {
                                    items(appList.filter { it.label.contains(search, true) }) { app ->
                                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(app.label, color = Color.White, fontWeight = FontWeight.Medium)
                                                Text(app.packageName, color = Color.LightGray, fontSize = 10.sp)
                                            }
                                            TextButton(onClick = {
                                                scope.launch {
                                                    importedDao.upsert(ImportedAppEntity(app.packageName, app.label, System.currentTimeMillis()))
                                                }
                                            }) { Text(if (importedApps.any { it.packageName == app.packageName }) "Fixado" else "Fixar") }
                                            TextButton(onClick = { openApp(app) }) { Text("Abrir") }
                                        }
                                        HorizontalDivider(color = Color.White.copy(alpha = .08f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (startOpen) {
                Surface(
                    Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 70.dp)
                        .width(270.dp).heightIn(max = 420.dp),
                    shape = RoundedCornerShape(20.dp), color = Color(0xF51B1920), shadowElevation = 20.dp
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BrandMark(compact = true)
                            Spacer(Modifier.width(10.dp))
                            Text("VirtualKage", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        HorizontalDivider(color = VirtualKageConfig.Pink.copy(alpha = .3f))
                        listOf("Área de trabalho", "Arquivos", "Navegador", "Aplicativos", "Configurações").forEach { label ->
                            Text(label, color = Color.White, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .clickable { window = label; startOpen = false; if (label == "Aplicativos") loadingApps = true }
                                .padding(11.dp))
                        }
                    }
                }
            }

            Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(62.dp)
                    .background(Color(0xF5100E13)).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = { startOpen = !startOpen }, colors = ButtonDefaults.buttonColors(containerColor = VirtualKageConfig.Pink),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) { Text("VK", color = VirtualKageConfig.Black, fontWeight = FontWeight.Black) }
                Text("Pesquisar", color = Color.LightGray, modifier = Modifier.weight(1f).clickable { window = "Aplicativos"; loadingApps = true })
                Text(time, color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun BrandMark(compact: Boolean = false) {
    Box(
        Modifier.size(if (compact) 42.dp else 66.dp).clip(RoundedCornerShape(if (compact) 13.dp else 20.dp))
            .background(Brush.linearGradient(listOf(VirtualKageConfig.Pink, VirtualKageConfig.LightPink, Color.White))),
        contentAlignment = Alignment.Center
    ) {
        Text("VK", color = Color(0xFF21131D), fontSize = if (compact) 15.sp else 25.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun NavItem(label: String, icon: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(icon, color = VirtualKageConfig.Pink, fontSize = 18.sp)
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}

@Composable
private fun FileWindow() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember { VirtualFileStore(context) }
    val scope = rememberCoroutineScope()
    var currentFolder by remember { mutableStateOf("") }
    var folders by remember { mutableStateOf<List<String>>(emptyList()) }
    var files by remember { mutableStateOf<List<com.virtualkage.app.files.FileEntry>>(emptyList()) }
    var used by remember { mutableLongStateOf(0L) }
    var message by remember { mutableStateOf("Disco C: privado do VirtualKage") }
    var exportTarget by remember { mutableStateOf<String?>(null) }
    var showFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<String?>(null) }
    var renamedFile by remember { mutableStateOf("") }

    fun refresh() {
        folders = store.listFolders(currentFolder)
        files = store.listFiles(currentFolder)
        used = store.getUsedBytes()
    }

    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching { store.importUri(context, uri, currentFolder) }
                    .onSuccess { message = "Importado: $it" }
                    .onFailure { message = "Falha ao importar: ${it.message}" }
                refresh()
            }
        }
    }
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val name = exportTarget
        if (uri != null && name != null) {
            scope.launch {
                runCatching { store.exportFile(context, name, uri, currentFolder) }
                    .onSuccess { message = "Arquivo exportado." }
                    .onFailure { message = "Falha ao exportar: ${it.message}" }
                exportTarget = null
            }
        }
    }

    LaunchedEffect(currentFolder) { refresh() }
    if (renameTarget != null) {
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Renomear arquivo") },
            text = { OutlinedTextField(value = renamedFile, onValueChange = { renamedFile = it }, singleLine = true, label = { Text("Novo nome") }) },
            confirmButton = { TextButton(onClick = {
                val ok = runCatching { store.renameFile(renameTarget!!, renamedFile.trim(), currentFolder) }.getOrDefault(false)
                message = if (ok) "Arquivo renomeado." else "Não foi possível renomear."
                renameTarget = null; refresh()
            }) { Text("Salvar") } },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancelar") } }
        )
    }
    if (showFolderDialog) {
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text("Nova pasta") },
            text = { OutlinedTextField(value = newFolderName, onValueChange = { newFolderName = it }, singleLine = true, label = { Text("Nome da pasta") }) },
            confirmButton = { TextButton(onClick = {
                val created = runCatching { store.createFolder(currentFolder, newFolderName.trim()) }.getOrDefault(false)
                message = if (created) "Pasta criada." else "Nome inválido ou pasta já existente."
                showFolderDialog = false; refresh()
            }) { Text("Criar") } },
            dismissButton = { TextButton(onClick = { showFolderDialog = false }) { Text("Cancelar") } }
        )
    }
    Column(Modifier.fillMaxSize()) {
        Text("Disco C:  •  armazenamento privado do VirtualKage", color = Color.LightGray)
        Text(if (currentFolder.isBlank()) "C:\\" else "C:\\$currentFolder", color = VirtualKageConfig.LightPink)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { importPicker.launch(arrayOf("*/*")) }) { Text("Importar") }
            OutlinedButton(onClick = { newFolderName = ""; showFolderDialog = true }) { Text("+ Pasta") }
            if (currentFolder.isNotBlank()) OutlinedButton(onClick = { currentFolder = currentFolder.substringBeforeLast('/', "") }) { Text("Voltar") }
        }
        Text(message, color = Color.LightGray, fontSize = 11.sp)
        LazyColumn(Modifier.weight(1f)) {
            items(folders) { name ->
                Row(Modifier.fillMaxWidth().clickable {
                    currentFolder = if (currentFolder.isBlank()) name else "$currentFolder/$name"
                }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("📁  $name", color = Color.White)
                }
            }
            items(files, key = { it.name }) { entry ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("📄", modifier = Modifier.padding(end = 8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entry.name, color = Color.White)
                        Text(formatBytes(entry.size), color = Color.LightGray, fontSize = 10.sp)
                    }
                    TextButton(onClick = { exportTarget = entry.name; exportPicker.launch(entry.name) }) { Text("Exportar") }
                    TextButton(onClick = { renameTarget = entry.name; renamedFile = entry.name }) { Text("Renomear") }
                    TextButton(onClick = { store.deleteFile(entry.name, currentFolder); refresh() }) { Text("Excluir") }
                }
            }
        }
        HorizontalDivider(color = Color.White.copy(alpha = .1f))
        Text("Espaço utilizado: ${formatBytes(used)}", color = VirtualKageConfig.Pink, modifier = Modifier.padding(top = 8.dp))
    }
}
private fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> "${bytes / (1024 * 1024)} MB"
}

private fun clock(): String = SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(Date())
