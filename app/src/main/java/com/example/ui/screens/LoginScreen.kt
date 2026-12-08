package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SessionStore
import com.example.ui.AppUiState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.HadirQuCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandLavenderPill
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.HadirQuHeroBrush
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KpiGreenBg
import com.example.ui.theme.KpiGreenFg
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerFg

@Composable
fun LoginScreen(
    state: AppUiState,
    onBaseUrlChange: (String) -> Unit,
    onSaveBaseUrl: () -> Unit,
    onResetBaseUrl: () -> Unit,
    onTestConnection: () -> Unit,
    onLogin: (String, String) -> Unit,
    onOpenPublicTap: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var serverExpanded by rememberSaveable { mutableStateOf(false) }

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandViolet,
        unfocusedBorderColor = BorderSoft,
        focusedContainerColor = Color(0xFFFAFBFD),
        unfocusedContainerColor = Color(0xFFFAFBFD)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Signature HadirQu Indigo-Blue Gradient Hero Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(HadirQuHeroBrush)
                        .drawBehind {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.11f),
                                radius = size.height * 0.65f,
                                center = Offset(size.width * 0.92f, size.height * 0.88f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = size.height * 0.42f,
                                center = Offset(size.width * 0.72f, size.height * 0.12f)
                            )
                        }
                        .padding(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "H",
                                    color = BrandViolet,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column {
                                Text(
                                    text = "HadirQu",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Sistem Presensi RFID",
                                    color = Color.White.copy(alpha = 0.86f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Selamat Datang!",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Pantau seluruh aktivitas presensi group Anda dari satu tempat.",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Editable Server Base URL Card right on the front page
                HadirQuCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { serverExpanded = !serverExpanded }
                            .padding(vertical = 2.dp)
                            .testTag("server_config_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandLavenderPill),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Dns,
                                contentDescription = "Server",
                                tint = BrandViolet,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Alamat Server",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                                StatusPill(
                                    text = if (state.isUsingDefaultUrl) "Default" else "Kustom",
                                    bgColor = if (state.isUsingDefaultUrl) BrandLavenderPill else KpiGreenBg,
                                    fgColor = if (state.isUsingDefaultUrl) BrandViolet else KpiGreenFg
                                )
                            }
                            Text(
                                text = state.baseUrl,
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (serverExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = "Ubah alamat server",
                            tint = InkMuted
                        )
                    }

                    AnimatedVisibility(visible = serverExpanded || state.baseUrlError != null || state.pingResult != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = state.baseUrlInput,
                                onValueChange = onBaseUrlChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("base_url_input"),
                                label = { Text("Base URL API v1") },
                                placeholder = { Text(SessionStore.DEFAULT_BASE_URL) },
                                supportingText = {
                                    Text(
                                        text = state.baseUrlError
                                            ?: "Biarkan default jika tidak diubah. Contoh LAN: http://192.168.1.10/presensi_rfid/api/v1/",
                                        fontSize = 11.sp
                                    )
                                },
                                isError = state.baseUrlError != null,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Done
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = inputColors
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onTestConnection,
                                    enabled = !state.isPinging,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ping_server_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    if (state.isPinging) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.WifiTethering,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cek Koneksi", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = onSaveBaseUrl,
                                    modifier = Modifier.testTag("save_base_url_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text("Simpan", fontSize = 12.sp)
                                }

                                IconButton(
                                    onClick = onResetBaseUrl,
                                    modifier = Modifier.testTag("reset_base_url_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestartAlt,
                                        contentDescription = "Reset ke server default",
                                        tint = InkMuted
                                    )
                                }
                            }

                            state.pingResult?.let { ping ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (ping.ok) KpiGreenBg else StatusDangerBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (ping.ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (ping.ok) KpiGreenFg else StatusDangerFg,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${ping.message} (${ping.latencyMs} ms)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (ping.ok) Color(0xFF065F46) else Color(0xFF991B1B),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Login Form Card
                HadirQuCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = 20.dp
                ) {
                    Text(
                        text = "Masuk Akun",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Gunakan akun Superadmin atau Admin Group HadirQu Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )

                    if (!state.loginError.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        ErrorBanner(message = state.loginError)
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input"),
                        label = { Text("Username") },
                        placeholder = { Text("contoh: admin.demo") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Person, contentDescription = null, tint = InkMuted)
                        },
                        isError = state.loginFieldErrors.containsKey("username"),
                        supportingText = state.loginFieldErrors["username"]?.let { msg ->
                            { Text(msg) }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(12.dp),
                        colors = inputColors
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = InkMuted)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.testTag("toggle_password_visibility")
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Tampilkan password",
                                    tint = InkMuted
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = state.loginFieldErrors.containsKey("password"),
                        supportingText = state.loginFieldErrors["password"]?.let { msg ->
                            { Text(msg) }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onLogin(username, password) }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = inputColors
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = { onLogin(username, password) },
                        enabled = !state.isLoggingIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandViolet)
                    ) {
                        if (state.isLoggingIn) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Memproses...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Masuk", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Quick hint for API.md §1 demo accounts (fills fields only when tapped)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Isi cepat demo:",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                        TextButton(
                            onClick = {
                                username = "superadmin"
                                password = "super123"
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Superadmin", fontSize = 11.sp, color = BrandIndigo)
                        }
                        Text("•", color = InkMuted, fontSize = 11.sp)
                        TextButton(
                            onClick = {
                                username = "admin.demo"
                                password = "admin123"
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Admin", fontSize = 11.sp, color = BrandIndigo)
                        }
                    }
                }

                // Public Terminal Tap Shortcut (no Bearer token required per API.md §6.10)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenPublicTap)
                        .testTag("public_tap_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(BrandLavenderPill),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Contactless,
                                contentDescription = null,
                                tint = BrandViolet,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Terminal Presensi (Tap Manual)",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                            Text(
                                text = "Simulasi tap kartu RFID via HWID tanpa login",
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
