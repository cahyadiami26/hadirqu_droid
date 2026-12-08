package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SessionStore
import com.example.data.model.User
import com.example.ui.AppRoute
import com.example.ui.AppUiState
import com.example.ui.MainViewModel
import com.example.ui.components.HadirQuBrandRow
import com.example.ui.components.HadirQuLogoMark
import com.example.ui.components.InitialAvatar
import com.example.ui.components.StatusPill
import com.example.ui.screens.AdminsScreen
import com.example.ui.screens.CardChangesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GroupsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.MoreMenuScreen
import com.example.ui.screens.RekapScreen
import com.example.ui.screens.TapPresensiScreen
import com.example.ui.screens.TerminalsScreen
import com.example.ui.screens.WaSettingsScreen
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandLavenderPill
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.HadirQuTheme
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KpiGreenBg
import com.example.ui.theme.KpiGreenFg
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerFg

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HadirQuTheme(darkTheme = false) {
                HadirQuAppRoot()
            }
        }
    }
}

private data class NavTab(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HadirQuAppRoot(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when {
        state.isBooting -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CanvasLight),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HadirQuLogoMark(size = 64.dp, cornerRadius = 18.dp, letterSize = 34.sp)
                    CircularProgressIndicator(color = BrandViolet, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
                }
            }
        }

        state.currentUser == null && state.showPublicTapScreen -> {
            BackHandler { vm.openPublicTapScreen(false) }
            Scaffold(
                containerColor = CanvasLight,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = { HadirQuBrandRow(logoSize = 30.dp, titleSize = 17.sp) },
                        navigationIcon = {
                            IconButton(
                                onClick = { vm.openPublicTapScreen(false) },
                                modifier = Modifier.testTag("public_tap_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    TapPresensiScreen(
                        baseUrl = state.baseUrl,
                        repository = vm.repository
                    )
                }
            }
        }

        state.currentUser == null -> {
            Scaffold(
                containerColor = CanvasLight,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    )
                }
            ) { _ ->
                LoginScreen(
                    state = state,
                    onBaseUrlChange = vm::onBaseUrlInputChange,
                    onSaveBaseUrl = { vm.saveBaseUrl() },
                    onResetBaseUrl = vm::resetBaseUrlToDefault,
                    onTestConnection = vm::testServerConnection,
                    onLogin = vm::login,
                    onOpenPublicTap = { vm.openPublicTapScreen(true) }
                )
            }
        }

        else -> {
            val user = state.currentUser!!
            AuthenticatedShell(
                user = user,
                state = state,
                vm = vm,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedShell(
    user: User,
    state: AppUiState,
    vm: MainViewModel,
    snackbarHostState: SnackbarHostState
) {
    var refreshSignal by remember { mutableIntStateOf(0) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }

    val primaryTabs = remember(user.isSuperAdmin) {
        if (user.isSuperAdmin) {
            listOf(
                NavTab(AppRoute.DASHBOARD, "Dashboard", Icons.Outlined.Dashboard, Icons.Filled.Dashboard),
                NavTab(AppRoute.GROUPS, "Group", Icons.Outlined.Apartment, Icons.Filled.Apartment),
                NavTab(AppRoute.MEMBERS, "Anggota", Icons.Outlined.PeopleOutline, Icons.Filled.People),
                NavTab(AppRoute.REKAP, "Rekap", Icons.Outlined.Assessment, Icons.Filled.Assessment),
                NavTab(AppRoute.MORE, "Lainnya", Icons.Outlined.GridView, Icons.Filled.GridView)
            )
        } else {
            listOf(
                NavTab(AppRoute.DASHBOARD, "Dashboard", Icons.Outlined.Dashboard, Icons.Filled.Dashboard),
                NavTab(AppRoute.MEMBERS, "Anggota", Icons.Outlined.PeopleOutline, Icons.Filled.People),
                NavTab(AppRoute.TERMINALS, "Terminal", Icons.Outlined.Router, Icons.Filled.Router),
                NavTab(AppRoute.REKAP, "Rekap", Icons.Outlined.Assessment, Icons.Filled.Assessment),
                NavTab(AppRoute.MORE, "Lainnya", Icons.Outlined.GridView, Icons.Filled.GridView)
            )
        }
    }

    val isSubScreen = state.backStack.isNotEmpty() || primaryTabs.none { it.route == state.currentRoute }

    BackHandler(enabled = isSubScreen || state.currentRoute != AppRoute.DASHBOARD) {
        vm.navigateBack()
    }

    val selectedTabRoute = if (primaryTabs.any { it.route == state.currentRoute }) {
        state.currentRoute
    } else {
        AppRoute.MORE
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = CanvasLight,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                        navigationIcon = {
                            if (isSubScreen) {
                                IconButton(
                                    onClick = { vm.navigateBack() },
                                    modifier = Modifier.testTag("subscreen_back_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali")
                                }
                            }
                        },
                        title = {
                            if (isSubScreen) {
                                Text(
                                    text = routeTitle(state.currentRoute, user.isSuperAdmin),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                            } else {
                                HadirQuBrandRow(logoSize = 32.dp, titleSize = 18.sp)
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { refreshSignal++ },
                                modifier = Modifier.testTag("toolbar_refresh_button")
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = "Muat ulang", tint = InkMuted)
                            }
                            // User profile pill matching top-right of uploaded screenshot
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFFAFBFD),
                                border = BorderStroke(1.dp, BorderSoft),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { showProfileDialog = true }
                                    .testTag("profile_pill_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    InitialAvatar(
                                        initial = user.initial,
                                        size = 30.dp,
                                        bgColor = BrandIndigo
                                    )
                                    Column {
                                        Text(
                                            text = user.displayName,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (user.isSuperAdmin) "Superadmin" else "Admin",
                                            fontSize = 10.sp,
                                            lineHeight = 11.sp,
                                            color = InkMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    )
                    HorizontalDivider(color = BorderSoft, thickness = 1.dp)
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = BorderSoft, thickness = 1.dp)
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 0.dp
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = selectedTabRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.icon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandViolet,
                                        selectedTextColor = BrandViolet,
                                        indicatorColor = BrandLavenderPill,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        primaryTabs.forEach { tab ->
                            val selected = selectedTabRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, fontSize = 11.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrandViolet,
                                    selectedTextColor = BrandViolet,
                                    indicatorColor = BrandLavenderPill,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (state.currentRoute) {
                        AppRoute.DASHBOARD -> DashboardScreen(
                            user = user,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            onNavigate = { target ->
                                if (primaryTabs.any { it.route == target }) vm.selectTopTab(target)
                                else vm.navigateToSubScreen(target)
                            },
                            onGroupsUpdated = { vm.refreshGroupsCache() }
                        )
                        AppRoute.GROUPS -> GroupsScreen(
                            user = user,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            onMessage = vm::emitMessage,
                            onGroupsChanged = vm::refreshGroupsCache
                        )
                        AppRoute.ADMINS -> AdminsScreen(
                            currentUser = user,
                            groups = state.cachedGroups,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            onMessage = vm::emitMessage
                        )
                        AppRoute.MEMBERS -> MembersScreen(
                            user = user,
                            groups = state.cachedGroups,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            onMessage = vm::emitMessage,
                            onOpenAttendance = { memberId -> vm.openMemberAttendance(memberId) }
                        )
                        AppRoute.TERMINALS -> TerminalsScreen(
                            user = user,
                            groups = state.cachedGroups,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            onMessage = vm::emitMessage
                        )
                        AppRoute.REKAP -> RekapScreen(
                            user = user,
                            groups = state.cachedGroups,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            initialMemberId = state.rekapInitialMemberId,
                            onClearInitialMember = vm::clearRekapInitialMember
                        )
                        AppRoute.MORE -> MoreMenuScreen(
                            user = user,
                            baseUrl = state.baseUrl,
                            onNavigate = vm::navigateToSubScreen,
                            onOpenServerDialog = { showServerDialog = true },
                            onLogout = vm::logout
                        )
                        AppRoute.CARD_CHANGES -> CardChangesScreen(
                            user = user,
                            groups = state.cachedGroups,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            onMessage = vm::emitMessage
                        )
                        AppRoute.LOGS -> LogsScreen(
                            user = user,
                            groups = state.cachedGroups,
                            repository = vm.repository,
                            refreshSignal = refreshSignal
                        )
                        AppRoute.WA_SETTINGS -> WaSettingsScreen(
                            user = user,
                            groups = state.cachedGroups,
                            repository = vm.repository,
                            refreshSignal = refreshSignal,
                            onMessage = vm::emitMessage
                        )
                        AppRoute.TAP_PRESENSI -> TapPresensiScreen(
                            baseUrl = state.baseUrl,
                            repository = vm.repository
                        )
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InitialAvatar(user.initial, size = 44.dp, bgColor = BrandIndigo)
                    Column {
                        Text(user.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                        text = if (user.isSuperAdmin) "Superadmin" else "Admin Group",
                        bgColor = BrandLavenderPill,
                        fgColor = BrandViolet
                    )
                    user.email?.let { Text("Email: $it", style = MaterialTheme.typography.bodySmall, color = InkPrimary) }
                    user.phone?.let { Text("Telepon: $it", style = MaterialTheme.typography.bodySmall, color = InkPrimary) }
                    HorizontalDivider(color = BorderSoft)
                    Text("Server Aktif:", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    Text(state.baseUrl, fontFamily = JetBrainsMono, fontSize = 11.sp, color = BrandViolet)
                    TextButton(
                        onClick = {
                            showProfileDialog = false
                            showServerDialog = true
                        }
                    ) {
                        Icon(Icons.Outlined.Dns, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ubah Alamat Server")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProfileDialog = false
                        vm.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDangerFg)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("Tutup") }
            }
        )
    }

    if (showServerDialog) {
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("Pengaturan Alamat Server", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.baseUrlInput,
                        onValueChange = vm::onBaseUrlInputChange,
                        label = { Text("Base URL API v1") },
                        placeholder = { Text(SessionStore.DEFAULT_BASE_URL) },
                        isError = state.baseUrlError != null,
                        supportingText = state.baseUrlError?.let { m -> { Text(m) } },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = vm::testServerConnection,
                            enabled = !state.isPinging,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.WifiTethering, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.isPinging) "Mengecek..." else "Cek /ping", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = vm::resetBaseUrlToDefault) {
                            Icon(Icons.Outlined.RestartAlt, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Default", fontSize = 12.sp)
                        }
                    }
                    state.pingResult?.let { ping ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (ping.ok) KpiGreenBg else StatusDangerBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (ping.ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (ping.ok) KpiGreenFg else StatusDangerFg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${ping.message} (${ping.latencyMs} ms)",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                    onClick = {
                        vm.saveBaseUrl {
                            showServerDialog = false
                            refreshSignal++
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) { Text("Batal") }
            }
        )
    }
}

private fun routeTitle(route: AppRoute, isSuperAdmin: Boolean): String = when (route) {
    AppRoute.DASHBOARD -> "Dashboard"
    AppRoute.GROUPS -> if (isSuperAdmin) "Manajemen Group" else "Identitas Group"
    AppRoute.ADMINS -> "Admin Group"
    AppRoute.MEMBERS -> "Daftar Anggota"
    AppRoute.TERMINALS -> "Terminal RFID"
    AppRoute.REKAP -> "Rekap & Kehadiran"
    AppRoute.MORE -> "Menu Lainnya"
    AppRoute.CARD_CHANGES -> "Riwayat Kartu"
    AppRoute.LOGS -> "Log Aktivitas"
    AppRoute.WA_SETTINGS -> "Pengaturan WhatsApp"
    AppRoute.TAP_PRESENSI -> "Tap Presensi Manual"
}
