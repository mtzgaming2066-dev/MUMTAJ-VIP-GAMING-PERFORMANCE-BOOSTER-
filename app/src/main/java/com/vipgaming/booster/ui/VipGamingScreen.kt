package com.vipgaming.booster.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
   when(tab){
    0 -> HomeScreen()
    1 -> VipScreen()
    2 -> SettingsScreen()
   }
  }
 }
}
@Composable fun GlassCard(title:String, desc:String){
 Card(colors=CardDefaults.cardColors(Color(0x33FFFFFF)),
  shape=RoundedCornerShape(24.dp), modifier=Modifier.fillMaxWidth().padding(vertical=6.dp)){
  Column(Modifier.padding(16.dp)){
   Text(title, color=Color.White, fontSize=18.sp)
   Text(desc, color=Color.Gray, fontSize=13.sp)
  }
 }
}
@Composable fun HomeScreen(){
 Column{
  Text("MTZ GAMING PERFORMANCE", color=Color.White, fontSize=22.sp)
  Text("FPS: 120  |  Device: Vivo  |  Status: Optimized", color=Color.Cyan, fontSize=13.sp)
  Spacer(Modifier.height(16.dp))
  GlassCard("FPS Booster","120 FPS Unlock")
  GlassCard("RAM Cleaner","Free RAM Instant")
  GlassCard("Ping Optimizer","Low Ping Mode")
  GlassCard("Game Launcher","All Games One Place")
  GlassCard("Battery Saver","Cool + Long Backup")
  GlassCard("CPU Cooler","Overheat Fix")
 }
}
@Composable fun VipScreen(){
 Column{
  Text("VIP TOOLS", color=Color.White, fontSize=22.sp)
  GlassCard("Vivo Sensitivity","Vivo Phone Special Sensi")
  GlassCard("Display / Smallest Width","DPI Changer 360 - 420")
  GlassCard("Aim Assist","Perfect Headshot Aim")
  GlassCard("Gyro Sensitivity","Gyro Full Control")
  GlassCard("Touch Optimizer","Fast Touch Response")
  GlassCard("Lag Fix","0 Lag Mode")
 }
}
@Composable fun SettingsScreen(){
 Column{
  Text("SETTINGS", color=Color.White, fontSize=22.sp)
  GlassCard("Theme","Liquid Glass / Dark")
  GlassCard("Performance Mode","Boost / Balance / Battery")
  GlassCard("Language","Hindi / English")
  GlassCard("Notifications","On / Off")
  GlassCard("Auto Boost","Auto Start on Game Open")
  GlassCard("About","MTZ GAMING PERFORMANCE V3")
 }
}
