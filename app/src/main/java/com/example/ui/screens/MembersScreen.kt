package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ApiException
import com.example.data.model.Group
import com.example.data.model.Member
import com.example.data.model.User
import com.example.data.repository.HadirQuRepository
import com.example.ui.components.ActiveStatusPill
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GroupFilterChips
import com.example.ui.components.HadirQuCard
import com.example.ui.components.ImmutableDeactivateDialog
import com.example.ui.components.InitialAvatar
import com.example.ui.components.LoadingBox
import com.example.ui.components.MonoBadge
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandLavenderPill
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KpiPurpleBg
import com.example.ui.theme.KpiPurpleFg
import com.example.ui.theme.StatusDangerFg
import com.example.util.DateUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MembersScreen(
    user: User,
    groups: List<Group>,
    repository: HadirQuRepository,
    refreshSignal: Int,
    onMessage: (String) -> Unit,
    onOpenAttendance: (Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf<Int?>(null) } // null = all, 1 = active, 0 = inactive
    var selectedGroupId by remember { mutableStateOf<Int?>(null) }

    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var members by remember { mutableStateOf<List<Member>>(emptyList()) }
    var reloadKey by remember { mutableIntStateOf(0) }

    var formTarget by remember { mutableStateOf<Member?>(null) }
    var isCreating by remember { mutableStateOf(false) }
    var cardChangeTarget by remember { mutableStateOf<Member?>(null) }
    var deleteTarget by remember { mutableStateOf<Member?>(null) }
    var immutablePrompt by remember { mutableStateOf<Pair<Member, String>?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    val groupNames = remember(groups) { groups.associate { it.id to it.name } }

    LaunchedEffect(searchQuery, activeFilter, selectedGroupId, refreshSignal, reloadKey) {
        if (searchQuery.isNotBlank()) delay(280L)
        isLoading = true
        error = null
        repository.getMembers(
            query = searchQuery,
            isActive = activeFilter,
            groupId = if (user.isSuperAdmin) selectedGroupId else null
        ).onSuccess { members = it }
            .onFailure { error = it.message ?: "Gagal memuat anggota." }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daftar Anggota", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                            Text(
                                "${members.size} anggota ditampilkan",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("member_search_input"),
                        placeholder = { Text("Cari nama, NIK, atau UID RFID...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = InkMuted) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Outlined.Close, "Hapus pencarian", tint = InkMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = BrandViolet,
                            unfocusedBorderColor = BorderSoft
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(null to "Semua", 1 to "Aktif", 0 to "Nonaktif").forEach { (value, label) ->
                            FilterChip(
                                selected = activeFilter == value,
                                onClick = { activeFilter = value },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandLavenderPill,
                                    selectedLabelColor = BrandViolet
                                )
                            )
                        }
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

            if (isLoading && members.isEmpty()) {
                item { LoadingBox("Memuat data anggota...") }
            } else if (members.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Anggota Tidak Ditemukan",
                        subtitle = "Ubah kata kunci pencarian atau tambah anggota baru.",
                        icon = Icons.Outlined.PeopleOutline
                    )
                }
            } else {
                items(members, key = { it.id }) { member ->
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InitialAvatar(
                                initial = member.initial,
                                size = 42.dp,
                                bgColor = if (member.active) BrandIndigo else InkMuted
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    ActiveStatusPill(member.active)
                                }
                                val sub = listOfNotNull(
                                    member.employeeCode,
                                    member.position,
                                    member.division,
                                    if (user.isSuperAdmin) groupNames[member.groupId] else null
                                ).joinToString(" • ")
                                if (sub.isNotBlank()) {
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!member.rfid1.isNullOrBlank()) {
                                        MonoBadge(
                                            text = member.rfid1,
                                            prefix = "RFID1",
                                            bgColor = KpiPurpleBg,
                                            fgColor = KpiPurpleFg
                                        )
                                    }
                                    if (!member.rfid2.isNullOrBlank()) {
                                        MonoBadge(text = member.rfid2, prefix = "RFID2")
                                    }
                                    if (member.rfid1.isNullOrBlank() && member.rfid2.isNullOrBlank()) {
                                        Text(
                                            "Belum ada kartu RFID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = BorderSoft, thickness = 0.8.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                TextButton(
                                    onClick = { onOpenAttendance(member.id) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Outlined.History, null, Modifier.size(16.dp), tint = BrandIndigo)
                                    Spacer(Modifier.size(4.dp))
                                    Text("Presensi", style = MaterialTheme.typography.labelSmall, color = BrandIndigo)
                                }
                                TextButton(
                                    onClick = { cardChangeTarget = member },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Outlined.CreditCard, null, Modifier.size(16.dp), tint = BrandViolet)
                                    Spacer(Modifier.size(4.dp))
                                    Text("Ganti Kartu", style = MaterialTheme.typography.labelSmall, color = BrandViolet)
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        isCreating = false
                                        formTarget = member
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, "Ubah anggota", Modifier.size(19.dp), tint = BrandViolet)
                                }
                                IconButton(
                                    onClick = { deleteTarget = member },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, "Hapus anggota", Modifier.size(19.dp), tint = StatusDangerFg)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                isCreating = true
                formTarget = Member(
                    id = 0,
                    groupId = selectedGroupId ?: user.groupId ?: groups.firstOrNull()?.id ?: 1,
                    name = ""
                )
            },
            containerColor = BrandViolet,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_member_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah Anggota")
        }
    }

    formTarget?.let { target ->
        MemberFormDialog(
            initial = target,
            isCreating = isCreating,
            isSuperAdmin = user.isSuperAdmin,
            groups = groups,
            onDismiss = { formTarget = null },
            onSubmit = { payload, setErr, setDone ->
                scope.launch {
                    val res = if (isCreating) repository.createMember(payload)
                    else repository.updateMember(target.id, payload)
                    res.onSuccess { msg ->
                        formTarget = null
                        onMessage(msg)
                        reloadKey++
                    }.onFailure { err ->
                        val apiErr = err as? ApiException
                        setErr(apiErr?.message ?: err.message ?: "Gagal menyimpan anggota.")
                        setDone()
                    }
                }
            }
        )
    }

    cardChangeTarget?.let { target ->
        QuickCardChangeDialog(
            member = target,
            onDismiss = { cardChangeTarget = null },
            onSubmit = { payload, setErr, setDone ->
                scope.launch {
                    repository.createCardChange(payload)
                        .onSuccess { msg ->
                            cardChangeTarget = null
                            onMessage(msg)
                            reloadKey++
                        }
                        .onFailure { err ->
                            setErr(err.message ?: "Gagal mencatat penggantian kartu.")
                            setDone()
                        }
                }
            }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Anggota?",
            message = "Hapus anggota \"${target.name}\"? Jika memiliki riwayat kehadiran, sistem akan menyarankan nonaktifkan.",
            isLoading = isDeleting,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                scope.launch {
                    isDeleting = true
                    repository.deleteMember(target.id)
                        .onSuccess { msg ->
                            deleteTarget = null
                            onMessage(msg)
                            reloadKey++
                        }
                        .onFailure { err ->
                            deleteTarget = null
                            val apiErr = err as? ApiException
                            if (apiErr?.isImmutable == true) {
                                immutablePrompt = target to apiErr.message
                            } else {
                                onMessage(apiErr?.message ?: err.message ?: "Gagal menghapus anggota.")
                            }
                        }
                    isDeleting = false
                }
            }
        )
    }

    immutablePrompt?.let { (target, msg) ->
        ImmutableDeactivateDialog(
            itemName = target.name,
            serverMessage = msg,
            onDismiss = { immutablePrompt = null },
            onDeactivate = {
                scope.launch {
                    repository.updateMember(target.id, mapOf("is_active" to 0))
                        .onSuccess {
                            immutablePrompt = null
                            onMessage("Anggota \"${target.name}\" dinonaktifkan.")
                            reloadKey++
                        }
                        .onFailure { err ->
                            immutablePrompt = null
                            onMessage(err.message ?: "Gagal menonaktifkan anggota.")
                        }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberFormDialog(
    initial: Member,
    isCreating: Boolean,
    isSuperAdmin: Boolean,
    groups: List<Group>,
    onDismiss: () -> Unit,
    onSubmit: (Map<String, Any?>, (String) -> Unit, () -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var empCode by remember { mutableStateOf(initial.employeeCode.orEmpty()) }
    var division by remember { mutableStateOf(initial.division.orEmpty()) }
    var position by remember { mutableStateOf(initial.position.orEmpty()) }
    var phone by remember { mutableStateOf(initial.phone.orEmpty()) }
    var email by remember { mutableStateOf(initial.email.orEmpty()) }
    var address by remember { mutableStateOf(initial.address.orEmpty()) }
    var rfid1 by remember { mutableStateOf(initial.rfid1.orEmpty()) }
    var rfid2 by remember { mutableStateOf(initial.rfid2.orEmpty()) }
    var selectedGroupId by remember { mutableStateOf(initial.groupId) }
    var isActive by remember { mutableStateOf(initial.active) }
    var groupMenuOpen by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var errText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (isCreating) "Tambah Anggota" else "Ubah Anggota", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                    label = { Text("Nama Lengkap *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = empCode,
                    onValueChange = { empCode = it },
                    label = { Text("Kode Karyawan / NIK") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = division,
                        onValueChange = { division = it },
                        label = { Text("Divisi") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = position,
                        onValueChange = { position = it },
                        label = { Text("Jabatan") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = rfid1,
                    onValueChange = { rfid1 = it.uppercase().filter { ch -> ch.isLetterOrDigit() } },
                    label = { Text("RFID 1 (4-30 hex)") },
                    placeholder = { Text("04AB112233") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rfid2,
                    onValueChange = { rfid2 = it.uppercase().filter { ch -> ch.isLetterOrDigit() } },
                    label = { Text("RFID 2 (cadangan, 4-30 hex)") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("No. HP / WhatsApp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat") },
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
                        errText = "Nama anggota wajib diisi."
                        return@Button
                    }
                    val r1 = rfid1.trim().uppercase()
                    val r2 = rfid2.trim().uppercase()
                    if (r1.isNotEmpty() && !DateUtils.isValidRfidHex(r1)) {
                        errText = "RFID 1 harus 4-30 karakter heksadesimal (0-9, A-F)."
                        return@Button
                    }
                    if (r2.isNotEmpty() && !DateUtils.isValidRfidHex(r2)) {
                        errText = "RFID 2 harus 4-30 karakter heksadesimal (0-9, A-F)."
                        return@Button
                    }
                    if (r1.isNotEmpty() && r1 == r2) {
                        errText = "RFID 1 dan RFID 2 tidak boleh sama."
                        return@Button
                    }
                    saving = true
                    errText = null
                    val payload = buildMap<String, Any?> {
                        if (isSuperAdmin && isCreating) put("group_id", selectedGroupId)
                        put("name", name.trim())
                        put("employee_code", empCode.trim().ifBlank { null })
                        put("division", division.trim().ifBlank { null })
                        put("position", position.trim().ifBlank { null })
                        put("phone", phone.trim().ifBlank { null })
                        put("email", email.trim().ifBlank { null })
                        put("address", address.trim().ifBlank { null })
                        put("rfid1", r1.ifBlank { null })
                        put("rfid2", r2.ifBlank { null })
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

@Composable
fun QuickCardChangeDialog(
    member: Member,
    onDismiss: () -> Unit,
    onSubmit: (Map<String, Any?>, (String) -> Unit, () -> Unit) -> Unit
) {
    var slot by remember { mutableStateOf("rfid1") }
    var newRfid by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var errText by remember { mutableStateOf<String?>(null) }

    val currentRfid = if (slot == "rfid1") member.rfid1 else member.rfid2

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Ganti Kartu RFID", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(member.name, style = MaterialTheme.typography.titleSmall, color = BrandViolet)
                if (!errText.isNullOrBlank()) ErrorBanner(errText.orEmpty())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("rfid1" to "Slot RFID 1", "rfid2" to "Slot RFID 2").forEach { (key, label) ->
                        FilterChip(
                            selected = slot == key,
                            onClick = { slot = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandLavenderPill,
                                selectedLabelColor = BrandViolet
                            )
                        )
                    }
                }
                Text(
                    text = "Kartu saat ini: ${currentRfid ?: "(kosong)"}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMono,
                    color = InkMuted
                )
                OutlinedTextField(
                    value = newRfid,
                    onValueChange = { newRfid = it.uppercase().filter(Char::isLetterOrDigit) },
                    label = { Text("UID Kartu Baru * (4-30 hex)") },
                    placeholder = { Text("04NEW112233") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(255) },
                    label = { Text("Alasan Penggantian *") },
                    placeholder = { Text("Kartu hilang / rusak") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                onClick = {
                    val clean = newRfid.trim().uppercase()
                    if (!DateUtils.isValidRfidHex(clean)) {
                        errText = "UID kartu baru harus 4-30 karakter heksadesimal."
                        return@Button
                    }
                    if (reason.isBlank()) {
                        errText = "Alasan penggantian wajib diisi."
                        return@Button
                    }
                    saving = true
                    errText = null
                    val payload = buildMap<String, Any?> {
                        put("member_id", member.id)
                        put("slot", slot)
                        if (!currentRfid.isNullOrBlank()) put("old_rfid", currentRfid)
                        put("new_rfid", clean)
                        put("reason", reason.trim())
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
