package com.virtualkage.app.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SettingsWindow(
    wallpaper: Int,
    onWallpaperChange: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Personalização", style = MaterialTheme.typography.titleMedium)
        Text("Plano de fundo")
        listOf("Rosa noturno", "Rosa intenso", "Malva", "Grafite", "Vinho", "Lavanda escura").forEachIndexed { index, name ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                RadioButton(selected = wallpaper == index, onClick = { onWallpaperChange(index) })
                Text(name)
            }
        }
        HorizontalDivider()
        Text("Sistema", style = MaterialTheme.typography.titleMedium)
        Text("VirtualKage 1.2.0 • Interface híbrida")
        Text("Importação de aplicativos: lista os apps instalados que possuem atividade de inicialização. Adicionar um app ao VirtualKage não desinstala nem modifica o app original.", color = Color.LightGray)
        Text("Telas externas: o suporte depende do fabricante, da versão do Android e da compatibilidade do aplicativo.", color = Color.LightGray)
    }
}
