package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Group
import com.example.data.model.Terminal
import com.example.data.model.User
import com.example.data.repository.HadirQuRepository
import com.example.ui.components.ActiveStatusPill
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GroupFilterChips
import com.example.ui.components.HadirQuCard
import com.example.ui.components.LoadingBox
import com.example.ui.components.MonoBadge
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KpiBlueBg
import com.example.ui.theme.KpiBlueFg
import com.example.ui.theme.StatusDangerFg
import com.example.util.DateUtils
import kotlinx.coroutines.launch

@Composable
fun TerminalsScreen(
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
    var terminals by remember { mutableStateOf<List<Terminal>>(emptyList()) }
    var reloadKey by remember { mutableIntStateOf(0) }

    var editing by remember { mutableStateOf<Terminal?>(null) }
    var isCreating by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Terminal?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    val groupNames = remember(groups) { groups.associate { it.id to it.name } }

    LaunchedEffect(selectedGroupId, refreshSignal, reloadKey) {
        isLoading = true
        error = null
        repository.getTerminals(groupId = if (user.isSuperAdmin) selectedGroupId else null)
            .onSuccess { terminals = it }
            .onFailure { error = it.message ?: "Gagal memuat terminal." }
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text("Terminal RFID", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                        Text(
                            "Daftar mesin ESP32 presensi terdaftar (HWID 4 digit hex).",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    if (user.isSuperAdmin && groups.isNotEmpty()) {
                        GroupFilterChips(
                            groups = groups,
                            selectedGroupId = selectedGroupId,
                            onSelect = { selectedGroupId = it }
                        )
                    }
                }
            }

            if (!error.isNullOrBlank()) {
                item { ErrorBanner(error.orEmpty(), onRetry = { reloadKey++ }) }
            }

            if (isLoading && terminals.isEmpty()) {
                item { LoadingBox("Memuat data terminal...") }
            } else if (terminals.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Terminal",
                        subtitle = "Daftarkan perangkat terminal presensi menggunakan tombol +.",
                        icon = Icons.Outlined.Router
                    )
                }
            } else {
                items(terminals, key = { it.id }) { terminal ->
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MonoBadge(
                                        text = terminal.hwid,
                                        prefix = "HWID",
                                        bgColor = KpiBlueBg,
                                        fgColor = KpiBlueFg
                                    )
                                    ActiveStatusPill(terminal.active)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = terminal.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                if (!terminal.location.isNullOrBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Icon(Icons.Outlined.LocationOn, null, Modifier.size(14.dp), tint = InkMuted)
                                        Text(
                                            text = terminal.location,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        isCreating = false
                                        editing = terminal
                                    }
                                ) {
                                    Icon(Icons.Outlined.Edit, "Ubah terminal", tint = BrandViolet)
                                }
                                IconButton(onClick = { deleteTarget = terminal }) {
                                    Icon(Icons.Outlined.DeleteOutline, "Hapus terminal", tint = StatusDangerFg)
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        val meta = listOfNotNull(
                            if (user.isSuperAdmin) groupNames[terminal.groupId] else null,
                            terminal.ipAddress?.let { "IP $it" },
                            terminal.firmwareVer?.let { "FW v$it" },
                            terminal.lastSeen?.let { "Terakhir aktif: $it" }
                        ).joinToString(" • ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                isCreating = true
                editing = Terminal(
                    id = 0,
                    groupId = selectedGroupId ?: user.groupId ?: groups.firstOrNull()?.id ?: 1,
                    hwid = "",
                    name = ""
                )
            },
            containerColor = BrandViolet,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_terminal_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah Terminal")
        }
    }

    editing?.let { target ->
        TerminalFormDialog(
            initial = target,
            isCreating = isCreating,
            isSuperAdmin = user.isSuperAdmin,
            groups = groups,
            onDismiss = { editing = null },
            onSubmit = { payload, setErr, setDone ->
                scope.launch {
                    val res = if (isCreating) repository.createTerminal(payload)
                    else repository.updateTerminal(target.id, payload)
                    res.onSuccess { msg ->
                        editing = null
                        onMessage(msg)
                        reloadKey++
                    }.onFailure { err ->
                        setErr(err.message ?: "Gagal menyimpan terminal.")
                        setDone()
                    }
                }
            }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Terminal?",
            message = "Hapus terminal \"${target.name}\" (${target.hwid})? Riwayat kehadiran tetap aman tersimpan.",
            isLoading = isDeleting,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                scope.launch {
                    isDeleting = true
                    repository.deleteTerminal(target.id)
                        .onSuccess { msg ->
                            deleteTarget = null
                            onMessage(msg)
                            reloadKey++
                        }
                        .onFailure { err ->
                            deleteTarget = null
                            onMessage(err.message ?: "Gagal menghapus terminal.")
                        }
                    isDeleting = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TerminalFormDialog(
    initial: Terminal,
    isCreating: Boolean,
    isSuperAdmin: Boolean,
    groups: List<Group>,
    onDismiss: () -> Unit,
    onSubmit: (Map<String, Any?>, (String) -> Unit, () -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var hwid by remember { mutableStateOf(initial.hwid) }
    var location by remember { mutableStateOf(initial.location.orEmpty()) }
    var selectedGroupId by remember { mutableStateOf(initial.groupId) }
    var isActive by remember { mutableStateOf(initial.active) }
    var groupMenuOpen by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var errText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (isCreating) "Tambah Terminal" else "Ubah Terminal", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!errText.isNullOrBlank()) ErrorBanner(errText.orEmpty())

                if (isSuperAdmin && groups.isNotEmpty() && isCreating) {
                    val label = groups.firstOrNull { it.id == selectedGroupId }?.name ?: "Pilih Group"
                    ExposedDropdownMenuBox(
                        expanded = groupMenuOpen,
                        onExpandedChange = { groupMenuOpen = !groupMenuOpen }
                    ) {
                        OutlinedTextField(
                            value = label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Group *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(groupMenuOpen) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = groupMenuOpen,
                            onDismissRequest = { groupMenuOpen = false }
                        ) {
                            groups.forEach { g ->
                                DropdownMenuItem(
                                    text = { Text(g.name) },
                                    onClick = {
                                        selectedGroupId = g.id
                                        groupMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Terminal *") },
                    placeholder = { Text("Terminal Pintu Utama") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hwid,
                    onValueChange = { hwid = it.uppercase().filter(Char::isLetterOrDigit).take(4) },
                    label = { Text("HWID * (4 digit hex)") },
                    placeholder = { Text("A1B2") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lokasi") },
                    placeholder = { Text("Lobi Utama") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Status Aktif")
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                onClick = {
                    if (name.isBlank()) {
                        errText = "Nama terminal wajib diisi."
                        return@Button
                    }
                    val cleanHwid = hwid.trim().uppercase()
                    if (!DateUtils.isValidHwidHex(cleanHwid)) {
                        errText = "HWID harus tepat 4 karakter heksadesimal (0-9, A-F)."
                        return@Button
                    }
                    saving = true
                    errText = null
                    val payload = buildMap<String, Any?> {
                        if (isSuperAdmin && isCreating) put("group_id", selectedGroupId)
                        put("name", name.trim())
                        put("hwid", cleanHwid)
                        put("location", location.trim().ifBlank { null })
                        put("is_active", if (isActive) 1 else 0)
                    }
                    onSubmit(payload, { errText = it }, { saving = false })
                }
            ) {
                Text(if (saving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Batal") }
        }
    )
}
