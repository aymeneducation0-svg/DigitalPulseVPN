package com.digitalpulse.vpn

import androidx.compose.runtime.*
import java.text.SimpleDateFormat
import java.util.*

data class Server(val country: String, val code: String, val host: String)
data class LogEntry(val time: String, val msg: String, val ip: String, val ok: Boolean)

val Servers = listOf(
    Server("United States", "US", "us.example.com"),
    Server("Germany", "DE", "de.example.com"),
    Server("Singapore", "SG", "sg.example.com"),
    Server("United Kingdom", "GB", "uk.example.com"),
    Server("Netherlands", "NL", "nl.example.com"),
    Server("France", "FR", "fr.example.com"),
    Server("India", "IN", "in.example.com"),
    Server("Japan", "JP", "jp.example.com"),
    Server("Canada", "CA", "ca.example.com"),
    Server("UAE", "AE", "ae.example.com")
)

val SshProtocols = listOf("SSH Direct", "HTTP Proxy", "SSL+Proxy", "SSL+HTTP", "Slow DNS")
val TlsProtocols = listOf("Direct TLS", "HTTP Proxy", "SSL Tunnel", "SSL+Proxy", "SSL+HTTP")

class AppState {
    var connected by mutableStateOf(false)
    var connecting by mutableStateOf(false)
    var server by mutableStateOf(Servers[0])
    var protocol by mutableStateOf("SSH · SSH Direct")
    var sni by mutableStateOf("")
    var payload by mutableStateOf("")
    var remaining by mutableLongStateOf(3600L)
    var account by mutableStateOf<String?>(null)
    val logs = mutableStateListOf<LogEntry>()

    fun log(msg: String, ip: String = "-", ok: Boolean = true) {
        val t = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logs.add(0, LogEntry(t, msg, ip, ok))
    }
    fun clearAll() {
        sni = ""; payload = ""; logs.clear(); remaining = 3600L
        server = Servers[0]; protocol = "SSH · SSH Direct"
    }
}

fun fmtTime(s: Long): String = "%02d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
