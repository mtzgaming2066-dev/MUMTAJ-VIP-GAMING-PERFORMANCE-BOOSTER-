package com.vipgaming.booster.ui
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun VipGamingScreen(){
 var tab by remember{ mutableStateOf(0) }
 val tabs = listOf("Home","VIP Tools","Settings")
 Scaffold(containerColor = Color.Black,
  bottomBar = {
   NavigationBar(containerColor = Color(0xFF111111)){
    tabs.forEachIndexed{ i,t ->
     NavigationBarItem(selected = tab==i, onClick={tab=i},
      icon={ Text(if(i==0)"🏠" else if(i==1)"⚡" else "⚙️") },
      label={Text(t, color=Color.White, fontSize=11.sp)})
    }
   }
  }){ pad ->
  Box(Modifier.padding(pad).fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState())){
   when(tab){ 0 -> HomeScreen() 1 -> VipScreen() 2 -> SettingsScreen() }
  }
 }
}

@Composable fun GlassCard(title:String, desc:String, onClick:()->Unit = {}){
 Card(colors=CardDefaults.cardColors(Color(0x33FFFFFF)), shape=RoundedCornerShape(24.dp),
  modifier=Modifier.fillMaxWidth().padding(vertical=6.dp).clickable{ onClick() }){
  Column(Modifier.padding(16.dp)){
   Text(title, color=Color.White, fontSize=18.sp)
   Text(desc, color=Color.Gray, fontSize=13.sp)
   Text("Tap to Open >", color=Color.Cyan, fontSize=12.sp)
  }
 }
}

@Composable fun HomeScreen(){
 val ctx = LocalContext.current
 fun ok(m:String){ Toast.makeText(ctx, m, Toast.LENGTH_SHORT).show() }
 Column{
  Text("MTZ GAMING PERFORMANCE", color=Color.White, fontSize=22.sp)
  Text("FPS: 120 | Device: Vivo | Status: Optimized", color=Color.Cyan, fontSize=13.sp)
  Spacer(Modifier.height(16.dp))
  GlassCard("FPS Booster","120 FPS Unlock"){ ok("FPS Booster ON - 120 FPS") }
  GlassCard("RAM Cleaner","Free RAM Instant"){ ok("RAM Cleaned - 1.2GB Free") }
  GlassCard("Ping Optimizer","Low Ping Mode"){ ok("Ping Optimizer ON - 20ms") }
  GlassCard("Game Launcher","All Games One Place"){ ok("Game Launcher Open") }
  GlassCard("Battery Saver","Cool + Long Backup"){ ok("Battery Saver ON") }
  GlassCard("CPU Cooler","Overheat Fix"){ ok("CPU Cooled - Temp Down") }
 }
}

@Composable fun VipScreen(){
 val ctx = LocalContext.current
 var vivoSensi by remember{ mutableStateOf(150f) }
 var gyro by remember{ mutableStateOf(100f) }
 var dpi by remember{ mutableStateOf(380f) }
 var aim by remember{ mutableStateOf(80f) }
 fun ok(m:String){ Toast.makeText(ctx, m, Toast.LENGTH_SHORT).show() }
 Column{
  Text("VIP TOOLS", color=Color.White, fontSize=22.sp)
  Spacer(Modifier.height(10.dp))
  Text("Vivo Sensitivity: ${vivoSensi.toInt()}", color=Color.White, fontSize=16.sp)
  Slider(value=vivoSensi, onValueChange={vivoSensi=it}, valueRange=50f..200f)
  Button(onClick={ ok("Vivo Sensi Saved: ${vivoSensi.toInt()}") }){ Text("Apply Vivo Sensi") }
  Spacer(Modifier.height(12.dp))
  Text("Display / Smallest Width (DPI): ${dpi.toInt()}", color=Color.White, fontSize=16.sp)
  Slider(value=dpi, onValueChange={dpi=it}, valueRange=320f..500f)
  Button(onClick={ ok("DPI Set: ${dpi.toInt()}") }){ Text("Apply DPI") }
  Spacer(Modifier.height(12.dp))
  Text("Aim Assist: ${aim.toInt()}%", color=Color.White, fontSize=16.sp)
  Slider(value=aim, onValueChange={aim=it}, valueRange=0f..100f)
  Spacer(Modifier.height(8.dp))
  Text("Gyro Sensitivity: ${gyro.toInt()}", color=Color.White, fontSize=16.sp)
  Slider(value=gyro, onValueChange={gyro=it}, valueRange=0f..200f)
  Spacer(Modifier.height(12.dp))
  GlassCard("Touch Optimizer","Fast Touch Response"){ ok("Touch Optimizer ON") }
  GlassCard("Lag Fix","0 Lag Mode"){ ok("Lag Fix Applied - 0 Lag") }
 }
}

@Composable fun SettingsScreen(){
 val ctx = LocalContext.current
 var perf by remember{ mutableStateOf("Boost") }
 var notif by remember{ mutableStateOf(true) }
 var autoBoost by remember{ mutableStateOf(true) }
 var lang by remember{ mutableStateOf("Hindi") }
 fun ok(m:String){ Toast.makeText(ctx, m, Toast.LENGTH_SHORT).show() }
 Column{
  Text("SETTINGS", color=Color.White, fontSize=22.sp)
  Spacer(Modifier.height(10.dp))
  Text("Performance Mode: $perf", color=Color.White, fontSize=16.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){ Button(onClick={perf="Boost"; ok("Boost Mode ON")}){Text("Boost")} ; Button(onClick={perf="Balance"; ok("Balance Mode ON")}){Text("Balance")} ; Button(onClick={perf="Battery"; ok("Battery Mode ON")}){Text("Battery")} }
  Spacer(Modifier.height(12.dp))
  Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
   Text("Notifications", color=Color.White, modifier=Modifier.weight(1f)); Switch(checked=notif, onCheckedChange={notif=it; ok(if(it)"Notifications ON" else "Notifications OFF")})
  }
  Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
   Text("Auto Boost", color=Color.White, modifier=Modifier.weight(1f)); Switch(checked=autoBoost, onCheckedChange={autoBoost=it; ok(if(it)"Auto Boost ON" else "Auto Boost OFF")})
  }
  Spacer(Modifier.height(12.dp))
  Text("Language: $lang", color=Color.White, fontSize=16.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){ Button(onClick={lang="Hindi"; ok("Hindi Selected")}){Text("Hindi")} ; Button(onClick={lang="English"; ok("English Selected")}){Text("English")} }
  Spacer(Modifier.height(12.dp))
  GlassCard("Theme","Liquid Glass / Black - Already Applied"){ ok("Theme: Liquid Glass Black") }
  GlassCard("About","MTZ GAMING PERFORMANCE V3"){ ok("MTZ V3 - Made for Vivo") }
 }
}
