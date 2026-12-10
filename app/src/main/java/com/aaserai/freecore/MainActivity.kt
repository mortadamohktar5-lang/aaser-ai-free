package com.aaserai.freecore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

private val Ink = Color(0xFF17202A)
private val Gold = Color(0xFFC9A34A)
private val Paper = Color(0xFFF7F4EF)

class MainActivity : ComponentActivity() {
    private lateinit var gateway: AiGateway
    private lateinit var keyStore: SecureKeyStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        keyStore = SecureKeyStore(this)
        gateway = AiGateway(keyStore)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Ink, secondary = Gold, background = Paper, surface = Color.White)) {
                AaserApp(
                    onSend = { prompt, provider, callback ->
                        lifecycleScope.launch {
                            val answer = runCatching { gateway.reply(prompt, provider) }
                                .getOrElse { "تعذر الاتصال: ${it.message ?: "خطأ غير معروف"}. تحقق من المفتاح والإنترنت." }
                            callback(answer)
                        }
                    },
                    onSaveKey = { provider, key -> keyStore.save(provider, key) },
                    hasKey = { provider -> keyStore.get(provider).isNotBlank() }
                )
            }
        }
    }
}

private data class ChatLine(val text: String, val user: Boolean)

@Composable
private fun AaserApp(
    onSend: (String, AiProvider, (String) -> Unit) -> Unit,
    onSaveKey: (AiProvider, String) -> Unit,
    hasKey: (AiProvider) -> Boolean
) {
    var provider by remember { mutableStateOf(AiProvider.GROQ) }
    var draft by remember { mutableStateOf("") }
    var showKeys by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf(ChatLine("مرحباً، أنا AASER AI. اختر مزوداً وأضف مفتاح API مجانيّاً للبدء.", false)) }

    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().background(Ink).padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("AASER AI", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("FREE INTELLIGENCE CORE", color = Color.White.copy(alpha = .72f), fontSize = 10.sp, letterSpacing = 1.5.sp)
            }
            TextButton(onClick = { showKeys = true }) { Text("المفاتيح", color = Color.White) }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AiProvider.entries.forEach { p ->
                FilterChip(selected = provider == p, onClick = { provider = p }, label = { Text(p.label, fontSize = 11.sp) })
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(messages) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.user) Arrangement.Start else Arrangement.End) {
                    Surface(color = if (msg.user) Ink else Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.widthIn(max = 320.dp)) {
                        Text(msg.text, color = if (msg.user) Color.White else Ink, modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                    }
                }
            }
            if (busy) item { Text("AASER يفكر...", color = Ink.copy(alpha = .6f), modifier = Modifier.padding(8.dp)) }
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().background(Color.White).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), placeholder = { Text("اكتب رسالتك...") }, shape = RoundedCornerShape(22.dp), maxLines = 4)
            Spacer(Modifier.width(8.dp))
            IconButton(enabled = draft.isNotBlank() && !busy, onClick = {
                val prompt = draft.trim()
                draft = ""
                messages.add(ChatLine(prompt, true))
                busy = true
                onSend(prompt, provider) { answer -> messages.add(ChatLine(answer, false)); busy = false }
            }) { Icon(Icons.Default.Send, contentDescription = "إرسال", tint = Gold) }
        }
    }
    if (showKeys) {
        var key by remember(provider) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showKeys = false },
            title = { Text("إعداد مفتاح API — ${provider.label}") },
            text = {
                Column {
                    Text("يُحفظ المفتاح مشفّراً على الجهاز. لا تضعه في ملفات المشروع أو GitHub.", fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key") }, singleLine = true)
                    Text(if (hasKey(provider)) "يوجد مفتاح محفوظ لهذا المزود." else "لا يوجد مفتاح محفوظ.", fontSize = 11.sp, color = Gold)
                }
            },
            confirmButton = { TextButton(onClick = { if (key.isNotBlank()) onSaveKey(provider, key.trim()); showKeys = false }) { Text("حفظ") } },
            dismissButton = { TextButton(onClick = { showKeys = false }) { Text("إغلاق") } }
        )
    }
}
