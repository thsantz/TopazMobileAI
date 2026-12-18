package com.thsantz.topazmobileai

import android.net.Uri
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Bg = Color(0xFF0B0D12)
private val Panel = Color(0xFF171B24)
private val Accent = Color(0xFF69D5C3)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel)) {
                TopazHome()
            }
        }
    }
}

@Composable
private fun TopazHome() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var videoInfo by remember { mutableStateOf<VideoInfo?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var codecReport by remember { mutableStateOf<CodecReport?>(null) }
    var scale by remember { mutableStateOf("2x") }
    var profile by remember { mutableStateOf("Equilibrado") }
    var model by remember { mutableStateOf("Auto (recomendado)") }
    var showModels by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Aguardando vídeo") }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { codecReport = withContext(Dispatchers.Default) { inspectCodecs() } }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            videoUri = uri
            videoInfo = null
            previewBitmap = null
            busy = true
            status = "Analisando arquivo…"
            scope.launch {
                try {
                    val info = withContext(Dispatchers.IO) { inspectVideo(context, uri) }
                    videoInfo = info
                    previewBitmap = withContext(Dispatchers.IO) { extractPreviewFrame(context, uri) }
                    status = if (previewBitmap != null) "Análise concluída — quadro de prévia extraído" else "Metadados lidos; prévia indisponível"
                } catch (e: Exception) {
                    status = "Não foi possível ler os metadados: ${e.message ?: "formato não reconhecido"}"
                } finally {
                    busy = false
                }
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Bg)) {
        val wide = maxWidth >= 700.dp
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(if (wide) 28.dp else 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TOPAZ", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("MOBILE AI  •  ANDROID", color = Accent, fontSize = 11.sp, letterSpacing = 2.sp)
                }
                Surface(color = Color(0xFF20332F), shape = RoundedCornerShape(50)) {
                    Text("BUILD 0.3.0", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Accent, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Restauração de vídeo", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Análise de origem e preparação para upscale por IA.", color = Color.LightGray, fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Movie, null, tint = Accent, modifier = Modifier.size(42.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(videoInfo?.title ?: if (videoUri == null) "Nenhum vídeo selecionado" else "Vídeo selecionado", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(videoInfo?.mimeType ?: "MP4 • MKV • MOV • formatos reconhecidos pelo Android", color = Color.Gray, fontSize = 11.sp, maxLines = 1)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { picker.launch(arrayOf("video/*")) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.FolderOpen, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Selecionar vídeo")
                    }
                }
            }
            previewBitmap?.let { bitmap ->
                Spacer(Modifier.height(12.dp))
                Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("PRÉVIA DO ORIGINAL", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                        Spacer(Modifier.height(8.dp))
                        Image(bitmap.asImageBitmap(), contentDescription = "Quadro extraído do vídeo original",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp))
                    }
                }
            }
            videoInfo?.let { info ->
                Spacer(Modifier.height(12.dp))
                SettingCard("Análise do vídeo") {
                    InfoLine("Resolução exibida", "${info.displayWidth} × ${info.displayHeight}")
                    InfoLine("Dimensão do arquivo", "${info.width} × ${info.height}")
                    InfoLine("Duração", info.durationText)
                    InfoLine("Rotação", "${info.rotation}°")
                    InfoLine("Bitrate informado", info.bitrateText)
                    InfoLine("Proporção aproximada", aspectRatio(info.displayWidth, info.displayHeight))
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Tune, null, tint = Accent)
                Spacer(Modifier.width(8.dp))
                Text("Configurações", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.height(10.dp))
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingCard("Escala", Modifier.weight(1f)) { ChoiceRow(listOf("2x", "3x", "4x"), scale) { scale = it } }
                    SettingCard("Perfil", Modifier.weight(1f)) { ChoiceRow(listOf("Rápido", "Equilibrado", "Qualidade"), profile) { profile = it } }
                }
            } else {
                SettingCard("Escala") { ChoiceRow(listOf("2x", "3x", "4x"), scale) { scale = it } }
                Spacer(Modifier.height(10.dp))
                SettingCard("Perfil de processamento") { ChoiceRow(listOf("Rápido", "Equilibrado", "Qualidade"), profile) { profile = it } }
            }
            Spacer(Modifier.height(10.dp))
            SettingCard("Modelo de IA") {
                OutlinedButton(onClick = { showModels = true }, modifier = Modifier.fillMaxWidth()) { Text(model, color = Color.White) }
                Text("Categorias de processamento planejadas; nenhum modelo neural está conectado nesta build.", color = Color.Gray, fontSize = 11.sp)
            }
            if (showModels) AlertDialog(
                onDismissRequest = { showModels = false },
                title = { Text("Perfil de restauração") },
                text = { Column {
                    listOf("Auto (recomendado)", "Restauração geral", "Recuperação de detalhes", "Redução de ruído", "Rostos").forEach {
                        TextButton(onClick = { model = it; showModels = false }) { Text(it) }
                    }
                } },
                confirmButton = { TextButton(onClick = { showModels = false }) { Text("Fechar") } }
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { status = "Motor de inferência de IA ainda não integrado nesta versão." },
                enabled = videoInfo != null && !busy,
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) { Text("INICIAR RESTAURAÇÃO", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(12.dp))
            Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("STATUS", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(status, color = Color.White, fontSize = 13.sp)
                    Text("Escala: $scale  •  Perfil: $profile  •  Modelo: $model", color = Color.Gray, fontSize = 10.sp)
                }
            }
            codecReport?.let { report ->
                Spacer(Modifier.height(12.dp))
                SettingCard("Diagnóstico de codecs do aparelho") {
                    InfoLine("Decodificadores de vídeo", report.decoderNames.size.toString())
                    InfoLine("Codificadores de vídeo", report.encoderNames.size.toString())
                    InfoLine("Decodificadores hardware", report.hardwareDecoders.size.toString())
                    InfoLine("Codificadores hardware", report.hardwareEncoders.size.toString())
                    Text("A lista completa de codecs será incluída no relatório técnico nas próximas etapas.", color = Color.Gray, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("PLATAFORMAS-ALVO", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Redmi Pad Pro • Galaxy S23 Snapdragon", color = Color.White, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Text("Build 0.3.0: leitura de metadados, extração de um quadro real de prévia e diagnóstico inicial de codecs. Ainda não há inferência IA nem exportação.", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

private fun aspectRatio(width: Int, height: Int): String {
    if (width <= 0 || height <= 0) return "Desconhecida"
    val ratio = width.toDouble() / height
    return when {
        kotlin.math.abs(ratio - 4.0 / 3.0) < 0.035 -> "4:3"
        kotlin.math.abs(ratio - 16.0 / 9.0) < 0.035 -> "16:9"
        kotlin.math.abs(ratio - 2.35) < 0.08 -> "Cinema (~2.35:1)"
        else -> String.format(java.util.Locale.US, "%.2f:1", ratio)
    }
}

@Composable
private fun SettingCard(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), content = {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            content()
        })
    }
}

@Composable
private fun ChoiceRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEach { item ->
            FilterChip(selected = selected == item, onClick = { onSelect(item) }, label = { Text(item, fontSize = 11.sp) })
        }
    }
}
