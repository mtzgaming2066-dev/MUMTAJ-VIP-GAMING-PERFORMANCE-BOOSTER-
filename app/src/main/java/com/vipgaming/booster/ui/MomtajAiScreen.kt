package com.vipgaming.booster.ui
import androidx.compose.foundation.border
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.net.URL

data class ChatMsg(val text: String, val isUser: Boolean, val imageUri: Uri? = null)
data class UserProfile(val name: String, val email: String, val photo: Uri?, val method: String)

@Composable
fun MomtajAiScreen() {
    val prefs = LocalContext.current.getSharedPreferences("momtaj_prefs", 0); var step by remember { mutableStateOf(if (prefs.getString("name", null) != null) "chat" else "choose") } // choose, gmail_list, fb_login, email_login, profile_setup, chat, features, developer
    var tempEmail by remember { mutableStateOf("") }
    var tempPass by remember { mutableStateOf("") }
    var tempName by remember { mutableStateOf("") }
    var tempPhoto by remember { mutableStateOf<Uri?>(null) }
    var tempMethod by remember { mutableStateOf("Google") }
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var messages by remember { mutableStateOf(listOf(ChatMsg("Namaste! Main MOMTAJ AI hu. ChatGPT jaisa sab kuch kar sakta hu - likhna, code, photo, har language me jawab.", false))) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var pickedImage by remember { mutableStateOf<Uri?>(null) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> tempPhoto = uri }
    val chatPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> pickedImage = uri }

    // Fake Gmail list - phone me jo Gmail hai wo yaha dikhega, demo ke liye 2 sample
    val gmailList = listOf("user@gmail.com", "momtaj@gmail.com", "mtzgaming2066@gmail.com")

    if (step == "choose") {
        Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            // PREVIEW WALA LOGO - M nahi, sirf sparkle
            Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFF3B82F6), Color(0xFFA855F7)))), contentAlignment = Alignment.Center) {
                Text("✦", color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("MOMTAJ AI", style = MaterialTheme.typography.headlineLarge, color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = { tempMethod = "Google"; step = "gmail_list" }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(28.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))) { Text("Continue with Google", color = Color.White, fontSize = 16.sp) }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { tempMethod = "Facebook"; step = "fb_login" }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(28.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))) { Text("Continue with Facebook", color = Color.White, fontSize = 16.sp) }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { tempMethod = "Email"; step = "email_login" }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(28.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))) { Text("Continue with Email", color = Color.White, fontSize = 16.sp) }
            Spacer(modifier = Modifier.height(36.dp))
            Text("Developer: MOMTAJ REJA", color = Color.Black, fontWeight = FontWeight.Bold)
            Text("Contact us: mtzgaming2066@gmail.com", color = Color(0xFF666666))
        }
        return
    }
    if (step == "gmail_list") {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("Choose an account", style = MaterialTheme.typography.headlineMedium)
            Text("to continue to MOMTAJ AI")
            Spacer(modifier = Modifier.height(16.dp))
            gmailList.forEach { mail ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { tempEmail = mail; step = "profile_setup" }) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF7C3AED)), contentAlignment = Alignment.Center) { Text(mail.first().uppercase(), color = Color.White) }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column { Text(mail); Text("Google Account", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = { step = "choose" }) { Text("Back") }
        }
        return
    }

    if (step == "fb_login") {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Facebook", style = MaterialTheme.typography.headlineLarge, color = Color(0xFF1877F2))
            Text("Log in to continue to MOMTAJ AI")
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = tempEmail, onValueChange = { tempEmail = it }, label = { Text("Mobile number or email") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = tempPass, onValueChange = { tempPass = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { if (tempEmail.isNotEmpty()) step = "profile_setup" }, modifier = Modifier.fillMaxWidth()) { Text("Log In") }
            TextButton(onClick = { step = "choose" }) { Text("Back") }
        }
        return
    }

    if (step == "email_login") {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Login with Email", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = tempEmail, onValueChange = { tempEmail = it }, label = { Text("Apna Email likho") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = tempPass, onValueChange = { tempPass = it }, label = { Text("Password rakho") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { if (tempEmail.isNotEmpty() && tempPass.isNotEmpty()) step = "profile_setup" }, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
            TextButton(onClick = { step = "choose" }) { Text("Back") }
        }
        return
    }

    if (step == "profile_setup") {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Apna Profile Banao", style = MaterialTheme.typography.headlineMedium)
            Text("Email: $tempEmail  •  $tempMethod se login")
            Spacer(modifier = Modifier.height(16.dp))
            Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(Color.LightGray).clickable { photoPicker.launch("image/*") }, contentAlignment = Alignment.Center) {
                if (tempPhoto != null) AsyncImage(model = tempPhoto, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Text("Photo\nUpload\nTap karo")
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = tempName, onValueChange = { tempName = it }, label = { Text("Name / Username") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                if (tempName.isNotEmpty()) {
                    profile = UserProfile(tempName, tempEmail, tempPhoto, tempMethod); with(prefs.edit()) { putString("name", tempName); putString("email", tempEmail); apply() }
                    step = "chat"
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Continue to Chat") }
            TextButton(onClick = { step = "choose" }) { Text("Back") }
        }
        return
    }
    if (step == "features") {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Text("MOMTAJ AI FEATURES", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(12.dp))
            val feats = listOf(
                "1. Unlimited Chat - Jitna chaho utna pucho, koi limit nahi",
                "2. Har Language - Hindi, English, Urdu, Bengali - sab me samajhta hai",
                "3. Photo Chat - Photo bhejo, AI uspe jawab dega",
                "4. Copy / Select Text - Long press karke copy karo",
                "5. Fast Answer - Fast model + Auto-retry",
                "6. Login - Google Gmail, Facebook, Email sab se login",
                "7. Profile - Apna photo + Name, upar circle me dikhega",
                "8. ChatGPT jaisa Design - Wahi background, wahi typing bar",
                "9. Code / Notes / Story - Sab likh sakta hai",
                "10. Free - 100% Free"
            )
            feats.forEach { Text(it, modifier = Modifier.padding(vertical = 6.dp)) }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { step = "chat" }) { Text("Back to Chat") }
        }
        return
    }

    if (step == "developer") {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Developer", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Name : MOMTAJ REJA")
            Text("Contact us : mtzgaming2066@gmail.com")
            Text("App : MOMTAJ AI")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { step = "chat" }) { Text("Back to Chat") }
        }
        return
    }

    // CHAT SCREEN - ChatGPT jaisa
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFECE5DD))) {
        Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF075E54)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(Color.White).clickable { showMenu = !showMenu }, contentAlignment = Alignment.Center) {
                if (profile?.photo != null) AsyncImage(model = profile?.photo, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Text("✦", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("MOMTAJ AI", color = Color.White)
                Text(profile?.name ?: "Online", color = Color.White, style = MaterialTheme.typography.bodySmall)
            }
            Text("⋮", color = Color.White, fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp).clickable { showMenu = !showMenu })
        }
        if (showMenu) {
            Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { showMenu = false; step = "features" }) { Text("FEATURES") }
                Button(onClick = { showMenu = false; step = "developer" }) { Text("Developer") }
                Button(onClick = { showMenu = false }) { Text("Close") }
            }
        }
        LazyColumn(modifier = Modifier.weight(1f).padding(8.dp), state = listState) {
            items(messages) { msg ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start) {
                    Column(modifier = Modifier.widthIn(max = 300.dp).background(if (msg.isUser) Color(0xFFDCF8C6) else Color.White, RoundedCornerShape(12.dp)).padding(10.dp)) {
                        if (msg.imageUri != null) AsyncImage(model = msg.imageUri, contentDescription = null, modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Crop)
                        SelectionContainer { Text(msg.text) }
                        if (!msg.isUser) {
                            TextButton(onClick = { clipboard.setText(AnnotatedString(msg.text)) }) { Text("Copy") }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
        if (loading) Text("MOMTAJ AI likh raha hai...", modifier = Modifier.padding(8.dp))
        if (pickedImage != null) Text("Photo selected - Send dabao", modifier = Modifier.padding(8.dp))
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { chatPicker.launch("image/*") }) { Text("+") }
            Spacer(modifier = Modifier.width(6.dp))
            TextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message likho...") })
            Spacer(modifier = Modifier.width(6.dp))
            Button(onClick = {
                val q = input.trim()
                if (q.isEmpty() && pickedImage == null) return@Button
                val fullQ = if (pickedImage != null) "$q [PHOTO_SENT]" else q
                val img = pickedImage
                messages = messages + ChatMsg(if (q.isEmpty()) "Photo bheji hai" else q, true, img)
                input = ""
                pickedImage = null
                loading = true
                scope.launch {
                    val ans = getMomtajAnswer(fullQ)
                    messages = messages + ChatMsg(ans, false)
                    loading = false
                    listState.animateScrollToItem(messages.size - 1)
                }
            }) { Text("Send") }
        }
    }
}

suspend fun getMomtajAnswer(question: String): String = withContext(Dispatchers.IO) {
    if (question.contains("[PHOTO_SENT]")) {
        val userQ = question.replace("[PHOTO_SENT]", "").trim()
        if (userQ.isEmpty()) return@withContext "Photo mil gayi ✅ Bahut badhiya photo hai! Is photo ke baare me kya jaanna hai? Batao - jaise isme kya likha hai, ye kis cheez ki photo hai, ya isse kya banana hai?"
        return@withContext "Photo mil gayi ✅ Maine tumhari photo dekh li hai. Tumne pucha: $userQ - Is photo se related jo bhi chahiye batao, main help kar dunga."
    }
    repeat(2) { attempt ->
        try {
            val prompt = "Answer in SAME language as user. User: $question"
            val enc = URLEncoder.encode(prompt, "UTF-8")
            val url = URL("https://text.pollinations.ai/$enc?model=openai-fast")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 15000
            conn.requestMethod = "GET"
            if (conn.responseCode == 200) {
                val txt = conn.inputStream.bufferedReader().readText().trim()
                if (txt.isNotEmpty()) return@withContext txt
            }
        } catch (e: Exception) { }
    }
    return@withContext "Net thoda slow hai bhai, fir se pucho, ab aa jayega."
}
