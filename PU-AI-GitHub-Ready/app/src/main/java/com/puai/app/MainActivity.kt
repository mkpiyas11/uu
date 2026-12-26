package com.puai.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast

private val Bg = Color(0xFF090B18)
private val Panel = Color(0xFF171A2D)
private val Purple = Color(0xFF9B6BFF)
private val Cyan = Color(0xFF55D9FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PuAiApp() }
    }
}

@Composable
private fun PuAiApp() {
    var page by remember { mutableStateOf("home") }
    var modelName by remember { mutableStateOf("") }
    var modelUri by remember { mutableStateOf<Uri?>(null) }
    var apiKey by remember { mutableStateOf("") }
    var voiceId by remember { mutableStateOf("") }
    var backendUrl by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf("PU AI" to "স্বাগতম! Coding mode ব্যবহার করতে GGUF মডেল Import করুন।")) }
    val context = LocalContext.current

    val pickModel = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            modelUri = uri
            modelName = uri.lastPathSegment ?: "GGUF model selected"
            Toast.makeText(context, "মডেল ফাইল নির্বাচন করা হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            messages = messages + ("তুমি" to spoken) + ("PU AI" to "তোমার কথা পাওয়া গেছে। সম্পূর্ণ Live AI উত্তর পেতে নিরাপদ backend ও realtime voice service সংযোগ করতে হবে।")
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, secondary = Cyan, background = Bg, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            when (page) {
                "live" -> LivePage(
                    onBack = { page = "home" },
                    onTalk = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "PU AI-কে বলুন")
                        }
                        try { speechLauncher.launch(intent) }
                        catch (_: Exception) { Toast.makeText(context, "এই ফোনে Speech Recognition পাওয়া যায়নি", Toast.LENGTH_LONG).show() }
                    }
                )
                "coding" -> CodingPage(
                    onBack = { page = "home" }, modelName = modelName, hasModel = modelUri != null,
                    input = input, onInput = { input = it }, messages = messages,
                    onSend = {
                        val q = input.trim()
                        if (q.isNotEmpty()) {
                            messages = messages + ("তুমি" to q) + ("PU AI" to if (modelUri == null) {
                                "NO MODEL AVAILABLE"
                            } else {
                                "মডেল নির্বাচন করা হয়েছে: $modelName\\nএই ZIP-এ GGUF inference engine এখনো যুক্ত নেই। আসল offline উত্তর চালাতে llama.cpp Android runtime/JNI যুক্ত করতে হবে।"
                            })
                            input = ""
                        }
                    }
                )
                "models" -> ModelsPage(onBack = { page = "home" }, modelName = modelName, onImport = { pickModel.launch(arrayOf("*/*")) })
                "settings" -> SettingsPage(
                    onBack = { page = "home" },
                    apiKey = apiKey, onApiKey = { apiKey = it },
                    voiceId = voiceId, onVoiceId = { voiceId = it },
                    backendUrl = backendUrl, onBackendUrl = { backendUrl = it }
                )
                else -> HomePage(
                    onLive = { page = "live" }, onCoding = { page = "coding" },
                    onModels = { page = "models" }, onSettings = { page = "settings" }
                )
            }
        }
    }
}

@Composable
private fun PageHeader(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White) }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun HomePage(onLive: () -> Unit, onCoding: () -> Unit, onModels: () -> Unit, onSettings: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF15112B), Bg)))) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(54.dp))
            Text("PU AI", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD4B8FF))
            Text("YOUR PERSONAL AI ASSISTANT", fontSize = 11.sp, color = Cyan, letterSpacing = 2.sp)
            Spacer(Modifier.height(52.dp))
            HomeTile("LIVE", "একটি বাটনে ভয়েস কথোপকথন", Icons.Default.GraphicEq, onLive)
            Spacer(Modifier.height(16.dp))
            HomeTile("CODING", "Offline GGUF coding mode", Icons.Default.Code, onCoding)
            Spacer(Modifier.height(16.dp))
            HomeTile("MODEL MANAGER", "GGUF মডেল Import", Icons.Default.Settings, onModels)
            Spacer(Modifier.height(16.dp))
            HomeTile("API CONFIGURATION", "Backend, API Key ও Voice ID", Icons.Default.Settings, onSettings)
            Spacer(Modifier.height(24.dp))
            Text("PU AI • Version 1.0", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun HomeTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LivePage(onBack: () -> Unit, onTalk: () -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        PageHeader("PU AI • LIVE", onBack)
        Spacer(Modifier.height(65.dp))
        Box(Modifier.size(180.dp).background(Brush.radialGradient(listOf(Purple, Color(0xFF272044), Bg)), RoundedCornerShape(100.dp)), contentAlignment = Alignment.Center) {
            Text("PU", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(28.dp))
        Text("PU AI LIVE", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("বাংলায় কথা বলতে নিচের বাটনে চাপ দিন", color = Color.LightGray)
        Spacer(Modifier.height(28.dp))
        Button(onClick = onTalk, shape = RoundedCornerShape(30.dp), modifier = Modifier.height(56.dp)) {
            Icon(Icons.Default.GraphicEq, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("কথা বলুন")
        }
        Spacer(Modifier.height(20.dp))
        Text("এটি বর্তমানে ফোনের Speech Recognition ব্যবহার করে। পূর্ণ real-time AI voice-এর জন্য backend ও streaming voice API সংযোগ বাকি।", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 28.dp))
    }
}

@Composable
private fun CodingPage(
    onBack: () -> Unit, modelName: String, hasModel: Boolean, input: String,
    onInput: (String) -> Unit, messages: List<Pair<String, String>>, onSend: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    Column(Modifier.fillMaxSize()) {
        PageHeader("PU AI • CODING", onBack)
        Text(if (hasModel) "Selected: $modelName" else "NO MODEL AVAILABLE", color = if (hasModel) Cyan else Color(0xFFFF8A8A), modifier = Modifier.padding(horizontal = 16.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages) { (who, body) ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(who, color = Cyan, fontWeight = FontWeight.Bold)
                        Text(body, color = Color.White)
                        if (body.contains("```") || body.contains("fun ") || body.contains("print(")) {
                            TextButton(onClick = { clipboard.setText(AnnotatedString(body)) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null)
                                Text("Copy")
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = input, onValueChange = onInput, modifier = Modifier.weight(1f), placeholder = { Text("কোডিং প্রশ্ন লিখুন") })
            Spacer(Modifier.width(8.dp))
            Button(onClick = onSend) { Text("Send") }
        }
    }
}

@Composable
private fun ModelsPage(onBack: () -> Unit, modelName: String, onImport: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(8.dp)) {
        PageHeader("MODEL MANAGER", onBack)
        Text("Offline GGUF model", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        Text(if (modelName.isBlank()) "কোনো মডেল নির্বাচন করা হয়নি" else "Selected: $modelName", color = Color.LightGray, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(16.dp))
        Button(onClick = onImport, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) { Text("ফোন থেকে GGUF Import") }
        Text("মডেল ডাউনলোডের সরাসরি ব্যবস্থা এবং llama.cpp inference engine এই starter ZIP-এ যুক্ত নেই। ৪ GB RAM ফোনে ছোট quantized মডেলও পরীক্ষা করে নিতে হবে।", color = Color.Gray, modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun SettingsPage(
    onBack: () -> Unit, apiKey: String, onApiKey: (String) -> Unit,
    voiceId: String, onVoiceId: (String) -> Unit, backendUrl: String, onBackendUrl: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(8.dp)) {
        PageHeader("API CONFIGURATION", onBack)
        Text("নিরাপদ API সেটআপ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        Text("API Key সরাসরি APK-তে সংরক্ষণ করা নিরাপদ নয়। Production ব্যবহারে key শুধু HTTPS backend-এর server-side secret হিসেবে রাখুন। এই স্ক্রিনটি এখন UI placeholder; API request পাঠায় বা key save করে না।", color = Color(0xFFFFD58A), modifier = Modifier.padding(horizontal = 16.dp))
        OutlinedTextField(value = backendUrl, onValueChange = onBackendUrl, label = { Text("Backend HTTPS URL") }, modifier = Modifier.fillMaxWidth().padding(12.dp), singleLine = true)
        OutlinedTextField(value = apiKey, onValueChange = onApiKey, label = { Text("ElevenLabs API Key (এখানে দেবেন না)") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth().padding(12.dp), singleLine = true)
        OutlinedTextField(value = voiceId, onValueChange = onVoiceId, label = { Text("ElevenLabs Voice ID") }, modifier = Modifier.fillMaxWidth().padding(12.dp), singleLine = true)
        Text("এই ইনপুটগুলো কেবল স্ক্রিনে থাকে; অ্যাপ বন্ধ করলে সংরক্ষিত থাকবে না। আসল সংযোগের আগে backend তৈরি ও নিরাপত্তা যাচাই করতে হবে।", color = Color.Gray, modifier = Modifier.padding(16.dp))
    }
}
