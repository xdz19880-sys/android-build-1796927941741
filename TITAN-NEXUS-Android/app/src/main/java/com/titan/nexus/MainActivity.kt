package com.titan.nexus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

private val Ink = Color(0xFF080D18)
private val Panel = Color(0xFF121B2B)
private val Cyan = Color(0xFF55D6E8)
private val Muted = Color(0xFF9BAFC4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TitanNexusApp() }
    }
}

data class ChatMessage(val text: String, val fromUser: Boolean)
data class NexusUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage("مرحباً. أنا TITAN NEXUS. أعمل حالياً في وضع النموذج المحلي التجريبي. اكتب مهمة لأحللها.", false)
    ),
    val input: String = "",
    val status: String = "LOCAL CORE • READY"
)

class NexusViewModel : ViewModel() {
    var state by mutableStateOf(NexusUiState())
        private set

    private val brain: NexusBrain = LocalPrototypeBrain()

    fun onInputChange(value: String) { state = state.copy(input = value) }

    fun send() {
        val prompt = state.input.trim()
        if (prompt.isEmpty()) return
        state = state.copy(
            input = "",
            messages = state.messages + ChatMessage(prompt, true),
            status = "ANALYZING • LOCAL"
        )
        viewModelScope.launch {
            val answer = brain.respond(prompt)
            state = state.copy(
                messages = state.messages + ChatMessage(answer, false),
                status = "LOCAL CORE • READY"
            )
        }
    }
}

interface NexusBrain {
    suspend fun respond(prompt: String): String
}

/** Safe starter brain. Replace with an on-device LLM adapter in the next milestone. */
class LocalPrototypeBrain : NexusBrain {
    override suspend fun respond(prompt: String): String {
        val normalized = prompt.lowercase()
        return when {
            normalized.contains("مشروع") || normalized.contains("project") ->
                "سأتعامل معها كمهمة مشروع: 1) تحديد الهدف، 2) تقسيم العمل، 3) تحديد الملفات والأدوات، 4) اختبار النتيجة. في هذه النسخة هذا تخطيط تجريبي محلي وليس تنفيذ ملفات فعلياً."
            normalized.contains("حلل") || normalized.contains("analyze") ->
                "أحتاج إلى المادة المراد تحليلها. أرفق نصاً أو ملفاً عند إضافة وحدة المستندات. لا أرسل أي بيانات إلى خادم في هذا النموذج."
            normalized.contains("مرحبا") || normalized.contains("السلام") ->
                "أهلاً بك. يمكنني استقبال هدفك وتحويله إلى خطة عمل. قدرات النموذج هنا تجريبية حتى نربط محرك LLM محلياً."
            else ->
                "استلمت طلبك: «$prompt». هذه نسخة الهيكل الأولي؛ الخطوة التالية هي ربط نموذج محلي حقيقي، ثم إضافة الذاكرة طويلة المدى والوكيل التنفيذي بصلاحيات محدودة."
        }
    }
}

@Composable
fun TitanNexusApp(vm: NexusViewModel = viewModel()) {
    val state = vm.state
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Cyan,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(
            Modifier.fillMaxSize().background(Ink).padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TITAN", color = Cyan, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("NEXUS", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    Text("PERSONAL INTELLIGENCE SYSTEM", color = Muted, style = MaterialTheme.typography.labelSmall)
                }
                Surface(color = Color(0xFF12313B), shape = RoundedCornerShape(50)) {
                    Text("● ONLINE UI", color = Cyan, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.height(18.dp))
            Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("NEXUS CORE", color = Cyan, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text(state.status, color = Muted, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModuleChip("BRAIN", "READY")
                        ModuleChip("MEMORY", "PLANNED")
                        ModuleChip("AGENT", "PLANNED")
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("CONVERSATION", color = Muted, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.messages) { message ->
                    MessageBubble(message)
                }
            }
            Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = state.input,
                        onValueChange = vm::onInputChange,
                        modifier = Modifier.weight(1f).padding(10.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        decorationBox = { inner ->
                            if (state.input.isEmpty()) Text("اكتب أمراً أو فكرة...", color = Muted)
                            inner()
                        }
                    )
                    Button(onClick = vm::send, colors = ButtonDefaults.buttonColors(containerColor = Cyan)) {
                        Text("إرسال", color = Ink, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("PRIVACY FIRST • LOCAL PROTOTYPE • v0.1.0", color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ModuleChip(name: String, status: String) {
    Surface(color = Color(0xFF1B293A), shape = RoundedCornerShape(9.dp)) {
        Column(Modifier.padding(horizontal = 9.dp, vertical = 7.dp)) {
            Text(name, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(status, color = Cyan, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement =
        if (message.fromUser) Arrangement.End else Arrangement.Start) {
        Surface(
            color = if (message.fromUser) Color(0xFF12313B) else Panel,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                message.text,
                color = Color.White,
                modifier = Modifier.padding(13.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
