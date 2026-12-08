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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ApiException
import com.example.data.model.Group
import com.example.data.model.User
import com.example.data.repository.HadirQuRepository
import com.example.ui.components.ActiveStatusPill
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorBanner
import com.example.ui.components.HadirQuCard
import com.example.ui.components.ImmutableDeactivateDialog
import com.example.ui.components.LoadingBox
import com.example.ui.components.MonoBadge
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.KpiPurpleBg
import com.example.ui.theme.KpiPurpleFg
import com.example.ui.theme.StatusDangerFg
import kotlinx.coroutines.launch

@Composable
fun GroupsScreen(
    user: User,
    repository: HadirQuRepository,
    refreshSignal: Int,
    onMessage: (String) -> Unit,
    onGroupsChanged: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var groups by remember { mutableStateOf<List<Group>>(emptyList()) }
    var reloadKey by remember { mutableIntStateOf(0) }

    var showFormFor by remember { mutableStateOf<Group?>(null) }
    var isCreating by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Group?>(null) }
    var immutablePrompt by remember { mutableStateOf<Pair<Group, String>?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    LaunchedEffect(refreshSignal, reloadKey) {
        isLoading = true
        error = null
        repository.getGroups()
            .onSuccess {
                groups = it
                onGroupsChanged()
            }
            .onFailure { error = it.message ?: "Gagal memuat daftar group." }
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (user.isSuperAdmin) "Manajemen Group" else "Identitas Group",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = if (user.isSuperAdmin) {
                            "Kelola seluruh instansi/perusahaan dan jadwal kerja."
                        } else {
                            "Admin dapat memperbarui nama, alamat, telepon, dan email group sendiri."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                item { ErrorBanner(error.orEmpty(), onRetry = { reloadKey++ }) }
            }

            if (isLoading && groups.isEmpty()) {
                item { LoadingBox("Memuat data group...") }
            } else if (groups.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Group",
                        subtitle = if (user.isSuperAdmin) "Tambahkan group pertama dengan tombol + di kanan bawah."
                        else "Data group Anda belum tersedia.",
                        icon = Icons.Outlined.Apartment
                    )
                }
            } else {
                items(groups, key = { it.id }) { group ->
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = group.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                    ActiveStatusPill(group.active)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MonoBadge(
                                        text = "${group.jamMasukShort} - ${group.jamPulangShort}",
                                        prefix = "Jam",
                                        bgColor = KpiPurpleBg,
                                        fgColor = KpiPurpleFg
                                    )
                                    MonoBadge(
                                        text = "${group.toleransiTerlambat} mnt",
                                        prefix = "Toleransi"
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        isCreating = false
                                        showFormFor = group
                                    },
                                    modifier = Modifier.testTag("edit_group_${group.id}")
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Ubah group", tint = BrandViolet)
                                }
                                if (user.isSuperAdmin) {
                                    IconButton(
                                        onClick = { deleteTarget = group },
                                        modifier = Modifier.testTag("delete_group_${group.id}")
                                    ) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = "Hapus group",
                                            tint = StatusDangerFg
                                        )
                                    }
                                }
                            }
                        }

                        val details = listOfNotNull(
                            group.address?.let { Icons.Outlined.LocationOn to it },
                            group.phone?.let { Icons.Outlined.Phone to it },
                            group.email?.let { Icons.Outlined.Email to it }
                        )
                        if (details.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                details.forEach { (icon, text) ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = InkMuted,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (user.isSuperAdmin) {
            FloatingActionButton(
                onClick = {
                    isCreating = true
                    showFormFor = Group(id = 0, name = "")
                },
                containerColor = BrandViolet,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("add_group_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Tambah Group")
            }
        }
    }

    showFormFor?.let { editing ->
        GroupFormDialog(
            initial = editing,
            isCreating = isCreating,
            isSuperAdmin = user.isSuperAdmin,
            onDismiss = { showFormFor = null },
            onSubmit = { payload, setErr, setDone ->
                scope.launch {
                    val res = if (isCreating) {
                        repository.createGroup(payload)
                    } else {
                        repository.updateGroup(editing.id, payload)
                    }
                    res.onSuccess { msg ->
                        showFormFor = null
                        onMessage(msg)
                        reloadKey++
                    }.onFailure { err ->
                        val apiErr = err as? ApiException
                        setErr(apiErr?.message ?: err.message ?: "Gagal menyimpan group.", apiErr?.fieldErrors ?: emptyMap())
                        setDone()
                    }
                }
            }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Group?",
            message = "Apakah Anda yakin ingin menghapus group \"${target.name}\"?",
            isLoading = isDeleting,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                scope.launch {
                    isDeleting = true
                    repository.deleteGroup(target.id)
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
                                onMessage(apiErr?.message ?: err.message ?: "Gagal menghapus group.")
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
                    repository.updateGroup(target.id, mapOf("is_active" to 0))
                        .onSuccess {
                            immutablePrompt = null
                            onMessage("Group \"${target.name}\" dinonaktifkan.")
                            reloadKey++
                        }
                        .onFailure { err ->
                            immutablePrompt = null
                            onMessage(err.message ?: "Gagal menonaktifkan group.")
                        }
                }
            }
        )
    }
}

@Composable
private fun GroupFormDialog(
    initial: Group,
    isCreating: Boolean,
    isSuperAdmin: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        payload: Map<String, Any?>,
        onError: (String, Map<String, String>) -> Unit,
        onDone: () -> Unit
    ) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var address by remember { mutableStateOf(initial.address.orEmpty()) }
    var phone by remember { mutableStateOf(initial.phone.orEmpty()) }
    var email by remember { mutableStateOf(initial.email.orEmpty()) }
    var jamMasuk by remember { mutableStateOf(initial.jamMasukShort) }
    var jamPulang by remember { mutableStateOf(initial.jamPulangShort) }
    var toleransi by remember { mutableStateOf(initial.toleransiTerlambat.toString()) }
    var isActive by remember { mutableStateOf(initial.active) }
    var saving by remember { mutableStateOf(false) }
    var errText by remember { mutableStateOf<String?>(null) }
    var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = {
            Text(
                text = if (isCreating) "Tambah Group" else "Ubah Group",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!errText.isNullOrBlank()) {
                    ErrorBanner(errText.orEmpty())
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Group *") },
                    isError = fieldErrors.containsKey("name"),
                    supportingText = fieldErrors["name"]?.let { m -> { Text(m) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telepon") },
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
                if (isSuperAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = jamMasuk,
                            onValueChange = { jamMasuk = it },
                            label = { Text("Jam Masuk") },
                            placeholder = { Text("08:00") },
                            leadingIcon = { Icon(Icons.Outlined.AccessTime, null, Modifier.size(18.dp)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jamPulang,
                            onValueChange = { jamPulang = it },
                            label = { Text("Jam Pulang") },
                            placeholder = { Text("17:00") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = toleransi,
                        onValueChange = { toleransi = it.filter(Char::isDigit) },
                        label = { Text("Toleransi Terlambat (menit)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Status Aktif", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isActive, onCheckedChange = { isActive = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                onClick = {
                    if (name.isBlank()) {
                        errText = "Nama group wajib diisi."
                        return@Button
                    }
                    saving = true
                    errText = null
                    val payload = buildMap<String, Any?> {
                        put("name", name.trim())
                        put("address", address.trim().ifBlank { null })
                        put("phone", phone.trim().ifBlank { null })
                        put("email", email.trim().ifBlank { null })
                        if (isSuperAdmin) {
                            put("jam_masuk", jamMasuk.trim().ifBlank { "08:00" })
                            put("jam_pulang", jamPulang.trim().ifBlank { "17:00" })
                            put("toleransi_terlambat", toleransi.toIntOrNull() ?: 15)
                            put("is_active", if (isActive) 1 else 0)
                        }
                    }
                    onSubmit(
                        payload,
                        { m, fe ->
                            errText = m
                            fieldErrors = fe
                        },
                        { saving = false }
                    )
                }
            ) {
                Text(if (saving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("Batal")
            }
        }
    )
}
