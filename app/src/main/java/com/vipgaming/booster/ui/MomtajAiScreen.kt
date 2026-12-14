package com.vipgaming.booster.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.net.URL

data class ChatMsg(val text: String, val isUser: Boolean)

@Composable
fun MomtajAiScreen() {
    var loggedIn by remember { mutableStateOf(false) }
    var messages by remember { mutableStateOf(listOf(ChatMsg("Namaste! Main MOMTAJ AI hu. Kisi bhi language me pucho, usi me jawab dunga. Photo bhi bhej sakte ho.", false))) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var pickedImage by remember { mutableStateOf<Uri?>(null) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        pickedImage = uri
    }

    if (!loggedIn) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("MOMTAJ AI", style = MaterialTheme.typography.headlineLarge)
            Text("ARTIFICIAL MOMTAJ AI - Unlimited Chat")
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { loggedIn = true }, modifier = Modifier.fillMaxWidth()) { Text("Continue with Google") }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { loggedIn = true }, modifier = Modifier.fillMaxWidth()) { Text("Continue with Facebook") }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { loggedIn = true }, modifier = Modifier.fillMaxWidth()) { Text("Continue with Email") }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { loggedIn = true }, modifier = Modifier.fillMaxWidth()) { Text("Continue with Phone") }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Login karte hi unlimited chat shuru ho jayega.")
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFECE5DD))) {
        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF075E54)).padding(14.dp)) {
            Text("MOMTAJ AI  •  Online", color = Color.White)
        }
        LazyColumn(modifier = Modifier.weight(1f).padding(8.dp), state = listState) {
            items(messages) { msg ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start) {
                    Box(modifier = Modifier.widthIn(max = 300.dp).background(if (msg.isUser) Color(0xFFDCF8C6) else Color.White, RoundedCornerShape(12.dp)).padding(10.dp)) {
                        Text(msg.text)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
        if (loading) { Text("MOMTAJ AI likh raha hai...", modifier = Modifier.padding(8.dp)) }
        if (pickedImage != null) { Text("Photo selected - Send dabao", modifier = Modifier.padding(8.dp)) }
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { picker.launch("image/*") }) { Text("+") }
            Spacer(modifier = Modifier.width(6.dp))
            TextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message likho...") })
            Spacer(modifier = Modifier.width(6.dp))
            Button(onClick = {
                val q = input.trim()
                if (q.isEmpty() && pickedImage == null) return@Button
                val fullQ = if (pickedImage != null) "$q [Photo bheji hai]" else q
                messages = messages + ChatMsg(if (q.isEmpty()) "Photo bheji hai" else q, true)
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
    try {
        val prompt = "Answer in the SAME language as user asked. User asked: $question"
        val enc = URLEncoder.encode(prompt, "UTF-8")
        val url = URL("https://text.pollinations.ai/$enc?model=openai")
        val conn = url.openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.requestMethod = "GET"
        if (conn.responseCode == 200) {
            val txt = conn.inputStream.bufferedReader().readText().trim()
            if (txt.isNotEmpty()) return@withContext txt
        }
        return@withContext "Sorry bhai, net slow hai, fir se try karo."
    } catch (e: Exception) {
        return@withContext "Net nahi hai bhai, net on karke fir se try karo."
    }
}
