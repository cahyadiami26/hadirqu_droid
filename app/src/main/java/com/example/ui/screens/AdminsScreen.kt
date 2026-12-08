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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import com.example.ui.components.InitialAvatar
import com.example.ui.components.LoadingBox
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.KpiBlueBg
import com.example.ui.theme.KpiBlueFg
import com.example.ui.theme.StatusDangerFg
import kotlinx.coroutines.launch

@Composable
fun AdminsScreen(
    currentUser: User,
    groups: List<Group>,
    repository: HadirQuRepository,
    refreshSignal: Int,
    onMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var admins by remember { mutableStateOf<List<User>>(emptyList()) }
    var reloadKey by remember { mutableIntStateOf(0) }

    var editingAdmin by remember { mutableStateOf<User?>(null) }
    var isCreating by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<User?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    val groupNames = remember(groups) { groups.associate { it.id to it.name } }

    LaunchedEffect(refreshSignal, reloadKey) {
        isLoading = true
        error = null
        repository.getAdmins()
            .onSuccess { admins = it }
            .onFailure { error = it.message ?: "Gagal memuat daftar admin." }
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
                    Text("Admin Group", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                    Text(
                        "Kelola akun administrator untuk setiap group (khusus Superadmin).",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                item { ErrorBanner(error.orEmpty(), onRetry = { reloadKey++ }) }
            }

            if (isLoading && admins.isEmpty()) {
                item { LoadingBox("Memuat daftar admin...") }
            } else if (admins.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Admin",
                        subtitle = "Tambahkan admin group baru menggunakan tombol +.",
                        icon = Icons.Outlined.Shield
                    )
                }
            } else {
                items(admins, key = { it.id }) { admin ->
                    val isSelf = admin.id == currentUser.id
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InitialAvatar(
                                initial = admin.initial,
                                size = 42.dp,
                                bgColor = if (admin.isSuperAdmin) BrandViolet else BrandBlue
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = admin.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                    ActiveStatusPill(admin.active)
                                }
                                Text(
                                    text = "@${admin.username}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                                Spacer(Modifier.height(4.dp))
                                val grpName = admin.groupId?.let { groupNames[it] ?: "Group #$it" } ?: "Semua Group"
                                StatusPill(
                                    text = grpName,
                                    bgColor = KpiBlueBg,
                                    fgColor = KpiBlueFg
                                )
                                if (!admin.email.isNullOrBlank() || !admin.phone.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = listOfNotNull(admin.email, admin.phone).joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        isCreating = false
                                        editingAdmin = admin
                                    }
                                ) {
                                    Icon(Icons.Outlined.Edit, "Ubah admin", tint = BrandViolet)
                                }
                                if (!isSelf) {
                                    IconButton(onClick = { deleteTarget = admin }) {
                                        Icon(Icons.Outlined.DeleteOutline, "Hapus admin", tint = StatusDangerFg)
                                    }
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
                editingAdmin = User(id = 0, username = "", groupId = groups.firstOrNull()?.id)
            },
            containerColor = BrandViolet,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_admin_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah Admin")
        }
    }

    editingAdmin?.let { admin ->
        AdminFormDialog(
            initial = admin,
            isCreating = isCreating,
            groups = groups,
            onDismiss = { editingAdmin = null },
            onSubmit = { payload, setErr, setDone ->
                scope.launch {
                    val res = if (isCreating) repository.createAdmin(payload)
                    else repository.updateAdmin(admin.id, payload)
                    res.onSuccess { msg ->
                        editingAdmin = null
                        onMessage(msg)
                        reloadKey++
                    }.onFailure { err ->
                        val apiErr = err as? ApiException
                        setErr(apiErr?.message ?: err.message ?: "Gagal menyimpan admin.")
                        setDone()
                    }
                }
            }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Admin?",
            message = "Hapus akun admin \"${target.displayName}\" (@${target.username})?",
            isLoading = isDeleting,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                scope.launch {
                    isDeleting = true
                    repository.deleteAdmin(target.id)
                        .onSuccess { msg ->
                            deleteTarget = null
                            onMessage(msg)
                            reloadKey++
                        }
                        .onFailure { err ->
                            deleteTarget = null
                            onMessage(err.message ?: "Gagal menghapus admin.")
                        }
                    isDeleting = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminFormDialog(
    initial: User,
    isCreating: Boolean,
    groups: List<Group>,
    onDismiss: () -> Unit,
    onSubmit: (Map<String, Any?>, (String) -> Unit, () -> Unit) -> Unit
) {
    var username by remember { mutableStateOf(initial.username) }
    var name by remember { mutableStateOf(initial.name.orEmpty()) }
    var email by remember { mutableStateOf(initial.email.orEmpty()) }
    var phone by remember { mutableStateOf(initial.phone.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var selectedGroupId by remember { mutableStateOf(initial.groupId ?: groups.firstOrNull()?.id) }
    var isActive by remember { mutableStateOf(initial.active) }
    var groupMenuExpanded by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var errText by remember { mutableStateOf<String?>(null) }

    val selectedGroupLabel = groups.firstOrNull { it.id == selectedGroupId }?.name
        ?: selectedGroupId?.let { "Group #$it" }
        ?: "Pilih Group"

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (isCreating) "Tambah Admin Group" else "Ubah Admin Group", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!errText.isNullOrBlank()) ErrorBanner(errText.orEmpty())

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username * (3-50 huruf/angka/._)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if (isCreating) "Password * (min 8 karakter)" else "Password Baru (opsional)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = groupMenuExpanded,
                    onExpandedChange = { groupMenuExpanded = !groupMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedGroupLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Group *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = groupMenuExpanded,
                        onDismissRequest = { groupMenuExpanded = false }
                    ) {
                        groups.forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g.name) },
                                onClick = {
                                    selectedGroupId = g.id
                                    groupMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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
                    if (username.trim().length < 3) {
                        errText = "Username minimal 3 karakter."
                        return@Button
                    }
                    if (name.isBlank()) {
                        errText = "Nama wajib diisi."
                        return@Button
                    }
                    if (isCreating && password.length < 8) {
                        errText = "Password minimal 8 karakter."
                        return@Button
                    }
                    if (selectedGroupId == null) {
                        errText = "Pilih group terlebih dahulu."
                        return@Button
                    }
                    saving = true
                    errText = null
                    val payload = buildMap<String, Any?> {
                        put("username", username.trim())
                        put("name", name.trim())
                        put("group_id", selectedGroupId)
                        put("email", email.trim().ifBlank { null })
                        put("phone", phone.trim().ifBlank { null })
                        put("is_active", if (isActive) 1 else 0)
                        if (password.isNotBlank()) put("password", password)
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
