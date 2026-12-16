package com.digitalpulse.vpn

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Security: block screenshots / screen recording / recents preview
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContent { DPTheme { DPApp() } }
    }
}

@Composable
fun DPApp() {
    var welcome by remember { mutableStateOf(true) }
    if (welcome) WelcomeScreen { welcome = false } else MainShell()
}

@Composable
fun WelcomeScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { delay(2800); onDone() }
    Column(
        Modifier.fillMaxSize().background(DP.bgBrush).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Image(
            painterResource(R.drawable.app_icon), null,
            Modifier.size(150.dp).clip(RoundedCornerShape(36.dp)), contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(32.dp))
        Text("Welcome To", color = DP.Sub, fontSize = 16.sp, letterSpacing = 3.sp, fontFamily = DP.font)
        Text("Digital Pulse Tunnel VPN", color = DP.Accent, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center, fontFamily = DP.font)
        Spacer(Modifier.height(48.dp))
        CircularProgressIndicator(color = DP.Accent, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(48.dp))
        Text("Creator: Digital Pulse Tea", color = DP.Sub, fontSize = 13.sp, letterSpacing = 1.5.sp)
    }
}

private data class NavItem(val label: String, val icon: ImageVector)
private data class MenuItem(val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShell() {
    val ctx = LocalContext.current
    val st = remember { AppState() }
    val scope = rememberCoroutineScope()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    var tab by remember { mutableIntStateOf(1) }
    var page by remember { mutableStateOf<String?>(null) }
    var dots by remember { mutableStateOf(false) }
    var addTime by remember { mutableStateOf(false) }

    val navs = listOf(
        NavItem("Account", Icons.Filled.AccountCircle), NavItem("Home", Icons.Filled.Home),
        NavItem("Log", Icons.Filled.Description), NavItem("Tool", Icons.Filled.Build)
    )
    val menus = listOf(
        MenuItem("Settings", Icons.Filled.Settings), MenuItem("HWID", Icons.Filled.Fingerprint),
        MenuItem("SSH Settings", Icons.Filled.Terminal), MenuItem("Slow DNS Settings", Icons.Filled.Dns),
        MenuItem("Xray", Icons.Filled.Bolt), MenuItem("Hysteria", Icons.Filled.Speed),
        MenuItem("Shadowsocks", Icons.Filled.VpnKey),
        MenuItem("Import Configuration", Icons.Filled.FileDownload),
        MenuItem("Export Configuration", Icons.Filled.FileUpload)
    )
    fun toast(s: String) = Toast.makeText(ctx, s, Toast.LENGTH_SHORT).show()
    BackHandler(page != null) { page = null }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = DP.Surface) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.app_icon), null,
                        Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Digital Pulse VPN", fontWeight = FontWeight.Bold, color = DP.Text)
                        Text("Secure Tunnel", color = DP.Accent, fontSize = 12.sp)
                    }
                }
                HorizontalDivider(color = DP.Accent.copy(alpha = .15f))
                menus.forEach { m ->
                    NavigationDrawerItem(
                        label = { Text(m.label) }, icon = { Icon(m.icon, null) }, selected = false,
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = DP.Surface, unselectedIconColor = DP.Accent,
                            unselectedTextColor = DP.Text),
                        onClick = {
                            scope.launch { drawer.close() }
                            when (m.label) {
                                "Import Configuration" -> toast("Import: backend coming soon")
                                "Export Configuration" -> toast("Export: backend coming soon")
                                else -> page = m.label
                            }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = DP.Bg,
            topBar = {
                TopAppBar(
                    title = { Text(page ?: "Digital Pulse VPN", fontWeight = FontWeight.Bold, fontFamily = DP.font) },
                    navigationIcon = {
                        if (page != null) IconButton({ page = null }) { Icon(Icons.Filled.ArrowBack, null) }
                        else IconButton({ scope.launch { drawer.open() } }) { Icon(Icons.Filled.Menu, null) }
                    },
                    actions = {
                        IconButton({ dots = true }) { Icon(Icons.Filled.MoreVert, null) }
                        DropdownMenu(dots, { dots = false }, modifier = Modifier.background(DP.Card)) {
                            DropdownMenuItem({ Text("Import/Export Config") },
                                { dots = false; toast("Config: backend coming soon") },
                                leadingIcon = { Icon(Icons.Filled.SwapVert, null, tint = DP.Accent) })
                            DropdownMenuItem({ Text("Clear Settings/Data") },
                                { dots = false; st.clearAll(); toast("Cleared") },
                                leadingIcon = { Icon(Icons.Filled.Delete, null, tint = DP.Accent) })
                            DropdownMenuItem({ Text("Add Time") },
                                { dots = false; addTime = true },
                                leadingIcon = { Icon(Icons.Filled.Timer, null, tint = DP.Accent) })
                            DropdownMenuItem({ Text("Exit") },
                                { dots = false; (ctx as? Activity)?.finish() },
                                leadingIcon = { Icon(Icons.Filled.ExitToApp, null, tint = DP.Danger) })
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DP.Bg, titleContentColor = DP.Text,
                        navigationIconContentColor = DP.Accent, actionIconContentColor = DP.Accent)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = DP.Surface) {
                    navs.forEachIndexed { i, n ->
                        NavigationBarItem(
                            selected = tab == i && page == null,
                            onClick = { tab = i; page = null },
                            icon = { Icon(n.icon, null) }, label = { Text(n.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Black, selectedTextColor = DP.Accent,
                                indicatorColor = DP.Accent, unselectedIconColor = DP.Sub,
                                unselectedTextColor = DP.Sub)
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize().background(DP.bgBrush)) {
                if (page != null) MenuPage(page!!, st)
                else when (tab) {
                    0 -> AccountScreen(st)
                    1 -> HomeScreen(st)
                    2 -> LogScreen(st)
                    else -> ToolScreen()
                }
            }
        }
    }
    if (addTime) AddTimeDialog(st) { addTime = false }
}
