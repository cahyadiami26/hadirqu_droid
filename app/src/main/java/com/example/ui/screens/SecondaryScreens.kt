package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CardChange
import com.example.data.model.Group
import com.example.data.model.LogEntry
import com.example.data.model.Member
import com.example.data.model.TapOutcome
import com.example.data.model.User
import com.example.data.repository.HadirQuRepository
import com.example.ui.AppRoute
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GroupFilterChips
import com.example.ui.components.HadirQuCard
import com.example.ui.components.LoadingBox
import com.example.ui.components.MonoBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrandLavenderPill
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KpiAmberBg
import com.example.ui.theme.KpiAmberFg
import com.example.ui.theme.KpiBlueBg
import com.example.ui.theme.KpiBlueFg
import com.example.ui.theme.KpiGreenBg
import com.example.ui.theme.KpiGreenFg
import com.example.ui.theme.KpiPurpleBg
import com.example.ui.theme.KpiPurpleFg
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerFg
import com.example.util.DateUtils
import kotlinx.coroutines.launch

// ===================== MORE MENU HUB =====================

private data class MenuTile(
    val route: AppRoute,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val bg: Color,
    val fg: Color
)

@Composable
fun MoreMenuScreen(
    user: User,
    baseUrl: String,
    onNavigate: (AppRoute) -> Unit,
    onOpenServerDialog: () -> Unit,
    onLogout: () -> Unit
) {
    val items = buildList {
        if (user.isSuperAdmin) {
            add(
                MenuTile(
                    AppRoute.ADMINS,
                    "Admin Group",
                    "Kelola akun administrator setiap group",
                    Icons.Outlined.Shield,
                    KpiBlueBg,
                    KpiBlueFg
                )
            )
            add(
                MenuTile(
                    AppRoute.TERMINALS,
                    "Terminal RFID",
                    "Pantau dan kelola perangkat ESP32",
                    Icons.Outlined.Router,
                    KpiPurpleBg,
                    KpiPurpleFg
                )
            )
        } else {
            add(
                MenuTile(
                    AppRoute.GROUPS,
                    "Identitas Group",
                    "Perbarui nama, alamat, telepon & email group",
                    Icons.Outlined.Apartment,
                    KpiPurpleBg,
                    KpiPurpleFg
                )
            )
        }
        add(
            MenuTile(
                AppRoute.CARD_CHANGES,
                "Riwayat Kartu RFID",
                "Log permanen penggantian kartu anggota",
                Icons.Outlined.CreditCard,
                KpiAmberBg,
                KpiAmberFg
            )
        )
        add(
            MenuTile(
                AppRoute.WA_SETTINGS,
                "Pengaturan WhatsApp",
                "Token Fonnte & template notifikasi otomatis",
                Icons.Outlined.Chat,
                KpiGreenBg,
                KpiGreenFg
            )
        )
        add(
            MenuTile(
                AppRoute.LOGS,
                "Log Aktivitas",
                "Audit login, perubahan data, dan tap presensi",
                Icons.Outlined.Description,
                KpiBlueBg,
                KpiBlueFg
            )
        )
        add(
            MenuTile(
                AppRoute.TAP_PRESENSI,
                "Tap Presensi Manual",
                "Simulasi tap RFID via HWID terminal",
                Icons.Outlined.Contactless,
                KpiPurpleBg,
                KpiPurpleFg
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Menu Lainnya", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                Text(
                    "Modul administrasi, audit, dan konfigurasi HadirQu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        items(items, key = { it.route.name }) { tile ->
            HadirQuCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("more_tile_${tile.route.name.lowercase()}"),
                contentPadding = 14.dp,
                onClick = { onNavigate(tile.route) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tile.bg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(tile.icon, contentDescription = null, tint = tile.fg, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tile.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(tile.subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = InkMuted)
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            HadirQuCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 14.dp,
                onClick = onOpenServerDialog
            ) {
                Text("Server Aktif", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                Spacer(Modifier.height(2.dp))
                Text(baseUrl, fontFamily = JetBrainsMono, fontSize = 12.sp, color = BrandViolet)
                Spacer(Modifier.height(4.dp))
                Text("Ketuk untuk ubah atau cek koneksi server", style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }
        }

        item {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusDangerBg,
                    contentColor = StatusDangerFg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("more_logout_button")
            ) {
                Text("Keluar dari Akun", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ===================== CARD CHANGES SCREEN =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardChangesScreen(
    user: User,
    groups: List<Group>,
    repository: HadirQuRepository,
    refreshSignal: Int,
    onMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedGroupId by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var list by remember { mutableStateOf<List<CardChange>>(emptyList()) }
    var members by remember { mutableStateOf<List<Member>>(emptyList()) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedGroupId, refreshSignal, reloadKey) {
        isLoading = true
        error = null
        val gId = if (user.isSuperAdmin) selectedGroupId else null
        repository.getCardChanges(groupId = gId)
            .onSuccess { list = it }
            .onFailure { error = it.message ?: "Gagal memuat riwayat kartu." }
        repository.getMembers(groupId = gId).onSuccess { members = it }
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Riwayat Perubahan Kartu", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                    Text(
                        "Catatan append-only permanen setiap penggantian kartu RFID anggota.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    if (user.isSuperAdmin && groups.isNotEmpty()) {
                        GroupFilterChips(groups, selectedGroupId, onSelect = { selectedGroupId = it })
                    }
                }
            }

            if (!error.isNullOrBlank()) {
                item { ErrorBanner(error.orEmpty(), onRetry = { reloadKey++ }) }
            }

            if (isLoading && list.isEmpty()) {
                item { LoadingBox("Memuat riwayat kartu...") }
            } else if (list.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Perubahan Kartu",
                        subtitle = "Riwayat akan muncul otomatis saat RFID anggota diubah atau dicatat lewat tombol +.",
                        icon = Icons.Outlined.CreditCard
                    )
                }
            } else {
                items(list, key = { it.id }) { item ->
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.memberName ?: "Anggota #${item.memberId}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            StatusPill(item.slot.uppercase(), BrandLavenderPill, BrandViolet)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MonoBadge(item.oldRfid ?: "(kosong)")
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(16.dp), tint = InkMuted)
                            MonoBadge(item.newRfid, bgColor = KpiGreenBg, fgColor = KpiGreenFg)
                        }
                        if (item.reason.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Alasan: ${item.reason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary
                            )
                        }
                        val meta = listOfNotNull(
                            item.changedByName?.let { "Oleh $it" },
                            item.createdAt
                        ).joinToString(" • ")
                        if (meta.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(meta, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = BrandViolet,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Catat Ganti Kartu")
        }
    }

    if (showAddDialog) {
        var selectedMember by remember { mutableStateOf(members.firstOrNull()) }
        var menuOpen by remember { mutableStateOf(false) }
        var slot by remember { mutableStateOf("rfid1") }
        var newRfid by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        var saving by remember { mutableStateOf(false) }
        var errText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!saving) showAddDialog = false },
            title = { Text("Catat Perubahan Kartu", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!errText.isNullOrBlank()) ErrorBanner(errText.orEmpty())
                    ExposedDropdownMenuBox(
                        expanded = menuOpen,
                        onExpandedChange = { menuOpen = !menuOpen }
                    ) {
                        OutlinedTextField(
                            value = selectedMember?.name ?: "Pilih Anggota",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Anggota *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuOpen) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.name) },
                                    onClick = {
                                        selectedMember = m
                                        menuOpen = false
                                    }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("rfid1" to "RFID 1", "rfid2" to "RFID 2").forEach { (k, label) ->
                            FilterChip(selected = slot == k, onClick = { slot = k }, label = { Text(label) })
                        }
                    }
                    val currentOld = selectedMember?.let { if (slot == "rfid1") it.rfid1 else it.rfid2 }
                    Text(
                        "Kartu lama: ${currentOld ?: "(kosong)"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMono,
                        color = InkMuted
                    )
                    OutlinedTextField(
                        value = newRfid,
                        onValueChange = { newRfid = it.uppercase().filter(Char::isLetterOrDigit) },
                        label = { Text("UID Kartu Baru * (4-30 hex)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it.take(255) },
                        label = { Text("Alasan *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                    onClick = {
                        val m = selectedMember
                        if (m == null) {
                            errText = "Pilih anggota terlebih dahulu."
                            return@Button
                        }
                        if (!DateUtils.isValidRfidHex(newRfid)) {
                            errText = "UID kartu baru harus 4-30 karakter heksadesimal."
                            return@Button
                        }
                        if (reason.isBlank()) {
                            errText = "Alasan wajib diisi."
                            return@Button
                        }
                        saving = true
                        val oldVal = if (slot == "rfid1") m.rfid1 else m.rfid2
                        val payload = buildMap<String, Any?> {
                            put("member_id", m.id)
                            put("slot", slot)
                            if (!oldVal.isNullOrBlank()) put("old_rfid", oldVal)
                            put("new_rfid", newRfid.trim().uppercase())
                            put("reason", reason.trim())
                        }
                        scope.launch {
                            repository.createCardChange(payload)
                                .onSuccess { msg ->
                                    showAddDialog = false
                                    onMessage(msg)
                                    reloadKey++
                                }
                                .onFailure { err ->
                                    errText = err.message ?: "Gagal menyimpan perubahan kartu."
                                    saving = false
                                }
                        }
                    }
                ) {
                    Text(if (saving) "Menyimpan..." else "Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }, enabled = !saving) { Text("Batal") }
            }
        )
    }
}

// ===================== ACTIVITY LOGS SCREEN =====================

@Composable
fun LogsScreen(
    user: User,
    groups: List<Group>,
    repository: HadirQuRepository,
    refreshSignal: Int
) {
    var selectedAction by remember { mutableStateOf<String?>(null) }
    var selectedGroupId by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var logs by remember { mutableStateOf<List<LogEntry>>(emptyList()) }
    var reloadKey by remember { mutableIntStateOf(0) }

    val actions = listOf(
        null to "Semua",
        "login" to "Login",
        "logout" to "Logout",
        "create" to "Create",
        "update" to "Update",
        "delete" to "Delete",
        "tap" to "Tap",
        "print" to "Print"
    )

    LaunchedEffect(selectedAction, selectedGroupId, refreshSignal, reloadKey) {
        isLoading = true
        error = null
        repository.getLogs(
            action = selectedAction,
            groupId = if (user.isSuperAdmin) selectedGroupId else null
        ).onSuccess { logs = it }
            .onFailure { error = it.message ?: "Gagal memuat log aktivitas." }
        isLoading = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Log Aktivitas", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    actions.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedAction == key,
                            onClick = { selectedAction = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandLavenderPill,
                                selectedLabelColor = BrandViolet
                            )
                        )
                    }
                }
                if (user.isSuperAdmin && groups.isNotEmpty()) {
                    GroupFilterChips(groups, selectedGroupId, onSelect = { selectedGroupId = it })
                }
            }
        }

        if (!error.isNullOrBlank()) {
            item { ErrorBanner(error.orEmpty(), onRetry = { reloadKey++ }) }
        }

        if (isLoading && logs.isEmpty()) {
            item { LoadingBox("Memuat log aktivitas...") }
        } else if (logs.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Belum Ada Log",
                    subtitle = "Tidak ada log aktivitas yang cocok dengan filter.",
                    icon = Icons.Outlined.Description
                )
            }
        } else {
            items(logs, key = { it.id }) { log ->
                val (bg, fg) = when (log.action.lowercase()) {
                    "create" -> KpiGreenBg to KpiGreenFg
                    "update" -> KpiBlueBg to KpiBlueFg
                    "delete" -> StatusDangerBg to StatusDangerFg
                    "tap" -> KpiPurpleBg to KpiPurpleFg
                    "login", "logout" -> KpiAmberBg to KpiAmberFg
                    else -> BrandLavenderPill to BrandViolet
                }
                HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 13.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(log.action.uppercase(), bg, fg)
                            Text(
                                text = log.username ?: "Sistem",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                        }
                        if (!log.entity.isNullOrBlank()) {
                            MonoBadge(
                                text = if (!log.entityId.isNullOrBlank()) "${log.entity}#${log.entityId}" else log.entity
                            )
                        }
                    }
                    if (!log.detailSummary.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(log.detailSummary, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = listOfNotNull(log.createdAt, log.ipAddress?.let { "IP $it" }).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMono,
                        color = InkMuted
                    )
                }
            }
        }
    }
}

// ===================== WHATSAPP SETTINGS SCREEN =====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaSettingsScreen(
    user: User,
    groups: List<Group>,
    repository: HadirQuRepository,
    refreshSignal: Int,
    onMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedGroupId by remember(groups, user) {
        mutableStateOf(if (user.isSuperAdmin) groups.firstOrNull()?.id else user.groupId)
    }
    var isLoading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var waEnabled by remember { mutableStateOf(false) }
    var tokenMasked by remember { mutableStateOf<String?>(null) }
    var tokenSet by remember { mutableStateOf(false) }
    var newToken by remember { mutableStateOf("") }
    var tplMasuk by remember { mutableStateOf("") }
    var tplPulang by remember { mutableStateOf("") }
    var tplTerlambat by remember { mutableStateOf("") }
    var reloadKey by remember { mutableIntStateOf(0) }

    val templateVars = listOf("{nama}", "{tanggal}", "{jam}", "{status}", "{group}")

    LaunchedEffect(selectedGroupId, refreshSignal, reloadKey) {
        if (user.isSuperAdmin && selectedGroupId == null) {
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        error = null
        repository.getWaSettings(groupId = if (user.isSuperAdmin) selectedGroupId else null)
            .onSuccess { s ->
                waEnabled = s.waEnabled
                tokenMasked = s.fonnteTokenMasked
                tokenSet = s.fonnteTokenSet
                tplMasuk = s.waTemplateMasuk
                tplPulang = s.waTemplatePulang
                tplTerlambat = s.waTemplateTerlambat
                newToken = ""
            }
            .onFailure { error = it.message ?: "Gagal memuat pengaturan WhatsApp." }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Pengaturan WhatsApp", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
            Text(
                "Notifikasi presensi otomatis via Fonnte gateway.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }

        if (user.isSuperAdmin) {
            if (groups.isEmpty()) {
                ErrorBanner("Belum ada group. Buat group terlebih dahulu untuk mengatur WhatsApp.")
            } else {
                GroupFilterChips(
                    groups = groups,
                    selectedGroupId = selectedGroupId,
                    onSelect = { selectedGroupId = it },
                    allowAll = false
                )
            }
        }

        if (!error.isNullOrBlank()) {
            ErrorBanner(error.orEmpty(), onRetry = { reloadKey++ })
        }

        if (isLoading) {
            LoadingBox("Memuat pengaturan WA...")
        } else {
            HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Aktifkan Notifikasi WA", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                        Text("Kirim pesan saat anggota tap presensi", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    Switch(checked = waEnabled, onCheckedChange = { waEnabled = it })
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = BorderSoft)
                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Token Fonnte:", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                    if (tokenSet && !tokenMasked.isNullOrBlank()) {
                        MonoBadge(tokenMasked.orEmpty(), bgColor = KpiGreenBg, fgColor = KpiGreenFg)
                    } else {
                        StatusPill("Belum diatur", KpiAmberBg, KpiAmberFg)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newToken,
                    onValueChange = { newToken = it },
                    label = { Text("Ganti Token Fonnte (opsional)") },
                    placeholder = { Text("Kosongkan jika tidak mengubah token") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Text("Template Pesan", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Variabel yang tersedia:", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    templateVars.forEach { v ->
                        AssistChip(
                            onClick = { tplMasuk = "$tplMasuk $v".trim() },
                            label = { Text(v, fontFamily = JetBrainsMono, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tplMasuk,
                    onValueChange = { tplMasuk = it },
                    label = { Text("Template Presensi Masuk") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tplPulang,
                    onValueChange = { tplPulang = it },
                    label = { Text("Template Presensi Pulang") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tplTerlambat,
                    onValueChange = { tplTerlambat = it },
                    label = { Text("Template Terlambat") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                enabled = !saving && (!user.isSuperAdmin || selectedGroupId != null),
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_wa_settings_button"),
                onClick = {
                    saving = true
                    val payload = buildMap<String, Any?> {
                        put("wa_enabled", if (waEnabled) 1 else 0)
                        if (newToken.isNotBlank()) put("fonnte_token", newToken.trim())
                        put("wa_template_masuk", tplMasuk)
                        put("wa_template_pulang", tplPulang)
                        put("wa_template_terlambat", tplTerlambat)
                    }
                    scope.launch {
                        repository.updateWaSettings(
                            groupId = if (user.isSuperAdmin) selectedGroupId else null,
                            payload = payload
                        ).onSuccess { (msg, updated) ->
                            tokenMasked = updated.fonnteTokenMasked
                            tokenSet = updated.fonnteTokenSet
                            newToken = ""
                            onMessage(msg)
                        }.onFailure { err ->
                            onMessage(err.message ?: "Gagal menyimpan pengaturan WA.")
                        }
                        saving = false
                    }
                }
            ) {
                if (saving) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(Icons.Outlined.Save, null, Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(if (saving) "Menyimpan..." else "Simpan Pengaturan", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ===================== TERMINAL TAP PRESENSI (PUBLIC / MANUAL) =====================

@Composable
fun TapPresensiScreen(
    baseUrl: String,
    repository: HadirQuRepository
) {
    val scope = rememberCoroutineScope()
    var hwid by remember { mutableStateOf("") }
    var rfid by remember { mutableStateOf("") }
    var rssi by remember { mutableStateOf("-55") }
    var sending by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var outcome by remember { mutableStateOf<TapOutcome?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Terminal Presensi (Tap Manual)", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
            Text(
                "Simulasi tap kartu RFID ke endpoint POST /terminal/presensi tanpa Bearer token.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Server: $baseUrl",
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                color = BrandViolet
            )
        }

        HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 18.dp) {
            if (!localError.isNullOrBlank()) {
                ErrorBanner(localError.orEmpty())
                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = hwid,
                onValueChange = { hwid = it.uppercase().filter(Char::isLetterOrDigit).take(4) },
                label = { Text("HWID Terminal * (4 digit hex)") },
                placeholder = { Text("A1B2") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tap_hwid_input")
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = rfid,
                onValueChange = { rfid = it.uppercase().filter(Char::isLetterOrDigit).take(30) },
                label = { Text("UID Kartu RFID * (4-30 hex)") },
                placeholder = { Text("04AB112233") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tap_rfid_input")
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = rssi,
                onValueChange = { rssi = it.filter { ch -> ch.isDigit() || ch == '-' } },
                label = { Text("RSSI WiFi (opsional, dBm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(18.dp))

            Button(
                enabled = !sending,
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("tap_submit_button"),
                onClick = {
                    if (!DateUtils.isValidHwidHex(hwid)) {
                        localError = "HWID harus tepat 4 karakter heksadesimal (contoh: A1B2)."
                        return@Button
                    }
                    if (!DateUtils.isValidRfidHex(rfid)) {
                        localError = "UID RFID harus 4-30 karakter heksadesimal (contoh: 04AB112233)."
                        return@Button
                    }
                    localError = null
                    sending = true
                    scope.launch {
                        outcome = repository.tapPresensi(hwid, rfid, rssi.toIntOrNull())
                        sending = false
                    }
                }
            ) {
                if (sending) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Mengirim Tap...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Outlined.Contactless, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Kirim Tap Presensi", fontWeight = FontWeight.Bold)
                }
            }
        }

        outcome?.let { res ->
            val (bg, fg, icon) = when (res.code) {
                "OK" -> Triple(KpiGreenBg, KpiGreenFg, Icons.Outlined.CheckCircle)
                "SUDAH_MASUK", "SUDAH_PULANG", "SUDAH_LENGKAP" -> Triple(KpiAmberBg, KpiAmberFg, Icons.Outlined.Info)
                else -> Triple(StatusDangerBg, StatusDangerFg, Icons.Outlined.ErrorOutline)
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = bg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(icon, null, tint = fg, modifier = Modifier.size(26.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.code,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                                fontSize = 13.sp
                            )
                            Text(
                                text = res.message,
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                        }
                    }

                    res.result?.let { r ->
                        HorizontalDivider(color = fg.copy(alpha = 0.25f))
                        if (!r.nama.isNullOrBlank()) {
                            Text(r.nama, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                        }
                        val roleInfo = listOfNotNull(r.jabatan, r.divisi, r.group).joinToString(" • ")
                        if (roleInfo.isNotBlank()) {
                            Text(roleInfo, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        val timeInfo = listOfNotNull(r.tanggal, r.jam).joinToString(" • ")
                        if (timeInfo.isNotBlank()) {
                            Text(
                                text = timeInfo,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = InkPrimary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            r.jenis?.let { StatusPill(it.uppercase(), Color.White, BrandViolet) }
                            (r.statusLabel ?: r.status)?.let { StatusPill(it.uppercase(), Color.White, fg) }
                        }
                    }
                }
            }
        }
    }
}
