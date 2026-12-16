package com.digitalpulse.vpn

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.security.MessageDigest

private fun Context.toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

/* ---------------- HOME ---------------- */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(st: AppState) {
    val scope = rememberCoroutineScope()
    var pickServer by remember { mutableStateOf(false) }
    var advanced by remember { mutableStateOf(false) }
    var addTime by remember { mutableStateOf(false) }

    LaunchedEffect(st.connected) {
        while (st.connected && st.remaining > 0) { delay(1000); st.remaining-- }
        if (st.connected) { st.connected = false; st.log("Time expired - disconnected", ok = false) }
    }
    val pulse = rememberInfiniteTransition(label = "p")
    val s by pulse.animateFloat(1f, 1.18f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "s")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {

        GlassCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 14.dp)) {
                    if (st.connected) Box(Modifier.size(150.dp).scale(s).clip(CircleShape)
                        .background(DP.Accent.copy(alpha = .12f)))
                    Box(Modifier.size(128.dp).clip(CircleShape)
                        .background(if (st.connected) DP.accentBrush else Brush.linearGradient(listOf(DP.Card, DP.Surface)))
                        .border(2.dp, DP.Accent.copy(alpha = .6f), CircleShape)
                        .clickable(enabled = !st.connecting) {
                            scope.launch {
                                if (st.connected) {
                                    st.connected = false; st.log("Disconnected", ok = false)
                                } else {
                                    st.connecting = true
                                    st.log("Connecting via ${st.protocol} to ${st.server.country}...")
                                    delay(1600)
                                    st.connecting = false; st.connected = true
                                    st.log("Connected (UI demo - backend pending)", st.server.host)
                                }
                            }
                        }, contentAlignment = Alignment.Center) {
                        if (st.connecting) CircularProgressIndicator(color = DP.Accent)
                        else Icon(Icons.Filled.PowerSettingsNew, "Connect", Modifier.size(56.dp),
                            tint = if (st.connected) Color.Black else DP.Accent)
                    }
                }
                Text(if (st.connecting) "CONNECTING" else if (st.connected) "CONNECTED" else "DISCONNECTED",
                    color = if (st.connected) DP.Accent else DP.Sub, fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp, fontFamily = DP.font)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Timer, null, tint = DP.Gold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(fmtTime(st.remaining), color = DP.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton({ addTime = true }, border = BorderStroke(1.dp, DP.Gold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DP.Gold)) {
                    Icon(Icons.Filled.AddCircle, null); Spacer(Modifier.width(6.dp)); Text("Add Time")
                }
            }
        }

        GlassCard(Modifier.clickable { pickServer = true }) {
            SectionTitle("Server")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(DP.accentBrush), contentAlignment = Alignment.Center) {
                    Text(st.server.code, color = Color.Black, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(st.server.country, color = DP.Text, fontWeight = FontWeight.Bold)
                    Text(st.server.host, color = DP.Sub, fontSize = 12.sp)
                }
                Icon(Icons.Filled.Public, null, tint = DP.Accent)
            }
        }

        GlassCard {
            SectionTitle("Protocol - SSH")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SshProtocols.forEach { p -> ProtoChip("SSH · $p", p, st) }
            }
            Spacer(Modifier.height(14.dp))
            SectionTitle("Protocol - TLS IP Tunnel")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TlsProtocols.forEach { p -> ProtoChip("TLS · $p", p, st) }
            }
        }

        GlassCard {
            Row(Modifier.fillMaxWidth().clickable { advanced = !advanced }, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Tune, null, tint = DP.Accent); Spacer(Modifier.width(10.dp))
                Text("Advanced Options", Modifier.weight(1f), color = DP.Text, fontWeight = FontWeight.Bold)
                Icon(if (advanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = DP.Sub)
            }
            if (advanced) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(st.sni, { st.sni = it }, label = { Text("Custom SNI") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), colors = dpFieldColors(), shape = RoundedCornerShape(14.dp))
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(st.payload, { st.payload = it }, label = { Text("Payload") }, minLines = 3,
                    modifier = Modifier.fillMaxWidth(), colors = dpFieldColors(), shape = RoundedCornerShape(14.dp))
            }
        }
    }

    if (pickServer) AlertDialog(
        onDismissRequest = { pickServer = false }, containerColor = DP.Surface,
        title = { Text("All Country Servers", color = DP.Text) },
        text = {
            LazyColumn {
                items(Servers) { sv ->
                    Row(Modifier.fillMaxWidth().clickable { st.server = sv; pickServer = false }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(36.dp).clip(CircleShape).background(DP.Card), contentAlignment = Alignment.Center) {
                            Text(sv.code, color = DP.Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(sv.country, color = DP.Text, modifier = Modifier.weight(1f))
                        if (sv == st.server) Icon(Icons.Filled.CheckCircle, null, tint = DP.Accent)
                    }
                }
            }
        },
        confirmButton = { TextButton({ pickServer = false }) { Text("Close", color = DP.Accent) } }
    )
    if (addTime) AddTimeDialog(st) { addTime = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProtoChip(key: String, label: String, st: AppState) {
    FilterChip(
        selected = st.protocol == key, onClick = { st.protocol = key }, label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DP.Accent, selectedLabelColor = Color.Black,
            containerColor = DP.Card, labelColor = DP.Text)
    )
}

@Composable
fun AddTimeDialog(st: AppState, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose, containerColor = DP.Surface,
        title = { Text("Add Time", color = DP.Text) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("+1 Hour" to 3600L, "+3 Hours" to 10800L, "+6 Hours" to 21600L, "+24 Hours" to 86400L).forEach { (l, v) ->
                    GradientButton(l, Icons.Filled.Timer) { st.remaining += v; st.log("Added $l"); onClose() }
                }
            }
        },
        confirmButton = { TextButton(onClose) { Text("Cancel", color = DP.Sub) } }
    )
}

/* ---------------- ACCOUNT ---------------- */
@Composable
fun AccountScreen(st: AppState) {
    val ctx = LocalContext.current
    var email by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.AccountCircle, null, Modifier.size(84.dp), tint = DP.Accent)
                Text(st.account ?: "Guest", color = DP.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(if (st.account == null) "Not signed in" else "Signed in", color = DP.Sub, fontSize = 12.sp)
            }
        }
        GlassCard {
            SectionTitle("Sign in")
            GradientButton("Continue With Google", Icons.Filled.Public) {
                st.account = "google.user@gmail.com"; ctx.toast("Google sign-in: backend coming soon")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), colors = dpFieldColors(), shape = RoundedCornerShape(14.dp))
            Spacer(Modifier.height(10.dp))
            GradientButton("Continue With Email", Icons.Filled.Email) {
                if (email.contains("@")) { st.account = email; ctx.toast("Email sign-in: backend coming soon") }
                else ctx.toast("Enter a valid email")
            }
        }
        GlassCard {
            OutlinedButton({ st.account = null; ctx.toast("Logged out") }, Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, DP.Accent), colors = ButtonDefaults.outlinedButtonColors(contentColor = DP.Accent)) {
                Icon(Icons.Filled.Logout, null); Spacer(Modifier.width(8.dp)); Text("Logout")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton({ st.account = null; st.clearAll(); ctx.toast("Signed out & data cleared") }, Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, DP.Danger), colors = ButtonDefaults.outlinedButtonColors(contentColor = DP.Danger)) {
                Icon(Icons.Filled.PersonRemove, null); Spacer(Modifier.width(8.dp)); Text("Signout")
            }
        }
    }
}

/* ---------------- LOG ---------------- */
@Composable
fun LogScreen(st: AppState) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (st.connected) Icons.Filled.CheckCircle else Icons.Filled.Cancel, null,
                    tint = if (st.connected) DP.Accent else DP.Danger)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(if (st.connected) "Connected" else "Disconnected", color = DP.Text, fontWeight = FontWeight.Bold)
                    Text("IP: " + (if (st.connected) st.server.host else "-"), color = DP.Sub, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (st.logs.isEmpty()) Text("No logs yet", color = DP.Sub)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(st.logs) { l ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(DP.Surface).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (l.ok) Icons.Filled.CheckCircle else Icons.Filled.Cancel, null,
                        tint = if (l.ok) DP.Accent else DP.Danger, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.msg, color = DP.Text, fontSize = 13.sp)
                        Text("IP: ${l.ip}", color = DP.Sub, fontSize = 11.sp)
                    }
                    Text(l.time, color = DP.Sub, fontSize = 11.sp)
                }
            }
        }
    }
}

/* ---------------- TOOLS ---------------- */
@Composable
fun ToolScreen() {
    var tool by remember { mutableStateOf<String?>(null) }
    val items = listOf(
        Triple("Check IP", Icons.Filled.Language, "ip"), Triple("DNS Changer", Icons.Filled.Dns, "dns"),
        Triple("Tethering Tools", Icons.Filled.Share, "teth"), Triple("Response Checker", Icons.Filled.Speed, "resp"),
        Triple("IP Finder", Icons.Filled.Search, "find")
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { (name, icon, id) ->
            GlassCard(Modifier.clickable { tool = if (tool == id) null else id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = DP.Accent); Spacer(Modifier.width(12.dp))
                    Text(name, Modifier.weight(1f), color = DP.Text, fontWeight = FontWeight.Bold)
                    Icon(if (tool == id) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = DP.Sub)
                }
                if (tool == id) { Spacer(Modifier.height(12.dp)); ToolBody(id) }
            }
        }
    }
}

@Composable
private fun ToolBody(id: String) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var out by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    when (id) {
        "ip" -> GradientButton("Check My IP", Icons.Filled.Search) {
            out = "Checking..."
            scope.launch {
                out = withContext(Dispatchers.IO) {
                    try { URL("https://api.ipify.org").readText() } catch (e: Exception) { "Error: ${e.message}" }
                }
            }
        }
        "dns" -> {
            Text("Quick presets (open Private DNS settings and paste host):", color = DP.Sub, fontSize = 12.sp)
            listOf("Cloudflare" to "one.one.one.one", "Google" to "dns.google", "Quad9" to "dns.quad9.net").forEach { (n, h) ->
                Spacer(Modifier.height(8.dp))
                GradientButton("$n  ($h)", Icons.Filled.Dns) {
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("dns", h)); ctx.toast("Copied $h")
                    try { ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (e: Exception) {}
                }
            }
        }
        "teth" -> GradientButton("Open Tethering Settings", Icons.Filled.Share) {
            try {
                ctx.startActivity(Intent("android.settings.TETHER_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) {
                try { ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                catch (e: Exception) { ctx.toast("Not available") }
            }
        }
        "resp" -> {
            OutlinedTextField(input, { input = it }, label = { Text("URL (https://...)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), colors = dpFieldColors())
            Spacer(Modifier.height(8.dp))
            GradientButton("Check Response", Icons.Filled.Speed) {
                out = "Checking..."
                scope.launch {
                    out = withContext(Dispatchers.IO) {
                        try {
                            val t = System.currentTimeMillis()
                            val c = URL(input.trim()).openConnection() as HttpURLConnection
                            c.connectTimeout = 8000; c.readTimeout = 8000; c.requestMethod = "HEAD"
                            val code = c.responseCode
                            "HTTP $code ${c.responseMessage ?: ""}\n${System.currentTimeMillis() - t} ms"
                        } catch (e: Exception) { "Error: ${e.message}" }
                    }
                }
            }
        }
        "find" -> {
            OutlinedTextField(input, { input = it }, label = { Text("Domain (example.com)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), colors = dpFieldColors())
            Spacer(Modifier.height(8.dp))
            GradientButton("Find IP", Icons.Filled.Search) {
                out = "Resolving..."
                scope.launch {
                    out = withContext(Dispatchers.IO) {
                        try { InetAddress.getAllByName(input.trim()).joinToString("\n") { it.hostAddress ?: "" } }
                        catch (e: Exception) { "Error: ${e.message}" }
                    }
                }
            }
        }
    }
    if (out.isNotEmpty()) { Spacer(Modifier.height(10.dp)); Text(out, color = DP.Accent, fontSize = 14.sp) }
}

/* ---------------- MENU PAGES ---------------- */
@Composable
fun MenuPage(title: String, st: AppState) {
    val ctx = LocalContext.current
    var toggles by remember { mutableStateOf(mapOf<String, Boolean>()) }
    val fields: List<String> = when (title) {
        "SSH Settings" -> listOf("Host", "Port", "Username", "Password")
        "Slow DNS Settings" -> listOf("Nameserver (NS)", "DNS Server", "Public Key")
        "Xray" -> listOf("Address", "Port", "UUID", "Network / Path", "TLS / SNI")
        "Hysteria" -> listOf("Server", "Auth", "Up Mbps", "Down Mbps", "OBFS")
        "Shadowsocks" -> listOf("Server", "Port", "Password", "Method")
        else -> emptyList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (title) {
            "HWID" -> {
                val id = remember {
                    val raw = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
                    MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }.take(24).uppercase()
                }
                GlassCard {
                    SectionTitle("Hardware ID")
                    Text(id, color = DP.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    GradientButton("Copy HWID", Icons.Filled.ContentCopy) {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("hwid", id)); ctx.toast("Copied")
                    }
                }
            }
            "Settings" -> GlassCard {
                SectionTitle("General")
                listOf("Auto Reconnect", "Kill Switch", "Block Ads", "Keep Screen On", "Notifications").forEach { k ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(k, Modifier.weight(1f), color = DP.Text)
                        Switch(toggles[k] ?: false, { toggles = toggles + (k to it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = DP.Accent, checkedThumbColor = Color.Black))
                    }
                }
            }
            else -> GlassCard {
                SectionTitle(title)
                fields.forEach { f ->
                    var v by remember { mutableStateOf("") }
                    OutlinedTextField(v, { v = it }, label = { Text(f) }, singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = dpFieldColors(),
                        shape = RoundedCornerShape(14.dp))
                }
                Spacer(Modifier.height(8.dp))
                GradientButton("Save", Icons.Filled.Check) { ctx.toast("Saved (UI demo)") }
            }
        }
    }
}
