package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Group
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandLavenderPill
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.HadirQuLogoBrush
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KpiAmberBg
import com.example.ui.theme.KpiAmberFg
import com.example.ui.theme.KpiBlueBg
import com.example.ui.theme.KpiBlueFg
import com.example.ui.theme.KpiGreenBg
import com.example.ui.theme.KpiGreenFg
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerFg

@Composable
fun HadirQuLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    cornerRadius: Dp = 10.dp,
    letterSize: TextUnit = 19.sp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(HadirQuLogoBrush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "H",
            color = Color.White,
            fontSize = letterSize,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = letterSize
        )
    }
}

@Composable
fun HadirQuBrandRow(
    modifier: Modifier = Modifier,
    logoSize: Dp = 34.dp,
    titleSize: TextUnit = 19.sp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HadirQuLogoMark(
            size = logoSize,
            cornerRadius = (logoSize.value * 0.28f).dp,
            letterSize = (logoSize.value * 0.52f).sp
        )
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = InkPrimary, fontWeight = FontWeight.Bold)) {
                    append("Hadir")
                }
                withStyle(SpanStyle(color = BrandIndigo, fontWeight = FontWeight.Bold)) {
                    append("Qu")
                }
            },
            fontSize = titleSize,
            maxLines = 1
        )
    }
}

/**
 * Pure white soft-elevated card matching the HadirQu web dashboard visual language.
 */
@Composable
fun HadirQuCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color = BorderSoft,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0x142A3B66),
                spotColor = Color(0x122A3B66)
            )
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * KPI stat card matching the 4 horizontal stat cards in the uploaded screenshot.
 */
@Composable
fun KpiStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    HadirQuCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        contentPadding = 14.dp,
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = InkPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            color = fgColor,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun ActiveStatusPill(active: Boolean, modifier: Modifier = Modifier) {
    if (active) {
        StatusPill("Aktif", KpiGreenBg, KpiGreenFg, modifier)
    } else {
        StatusPill("Nonaktif", StatusDangerBg, StatusDangerFg, modifier)
    }
}

@Composable
fun AttendanceStatusPill(status: String, modifier: Modifier = Modifier) {
    val (label, bg, fg) = when (status.lowercase()) {
        "hadir" -> Triple("Hadir", KpiGreenBg, KpiGreenFg)
        "terlambat" -> Triple("Terlambat", KpiAmberBg, KpiAmberFg)
        "pulang_cepat" -> Triple("Pulang Cepat", StatusDangerBg, StatusDangerFg)
        "lembur" -> Triple("Lembur", KpiBlueBg, KpiBlueFg)
        else -> Triple(status.replace('_', ' ').uppercase(), BrandLavenderPill, BrandViolet)
    }
    StatusPill(label, bg, fg, modifier)
}

@Composable
fun TapTypePill(tapType: String, modifier: Modifier = Modifier) {
    val isMasuk = tapType.equals("masuk", ignoreCase = true)
    StatusPill(
        text = if (isMasuk) "MASUK" else "PULANG",
        bgColor = if (isMasuk) BrandLavenderPill else KpiBlueBg,
        fgColor = if (isMasuk) BrandViolet else BrandBlue,
        modifier = modifier
    )
}

@Composable
fun MonoBadge(
    text: String,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    bgColor: Color = Color(0xFFF1F5F9),
    fgColor: Color = InkPrimary
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, BorderSoft)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!prefix.isNullOrBlank()) {
                Text(
                    text = prefix,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            Text(
                text = text,
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun InitialAvatar(
    initial: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    bgColor: Color = BrandIndigo
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial.take(1).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp
        )
    }
}

@Composable
fun GroupFilterChips(
    groups: List<Group>,
    selectedGroupId: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    allowAll: Boolean = true
) {
    if (groups.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (allowAll) {
            FilterChip(
                selected = selectedGroupId == null,
                onClick = { onSelect(null) },
                label = { Text("Semua Group") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandLavenderPill,
                    selectedLabelColor = BrandViolet
                )
            )
        }
        groups.forEach { group ->
            FilterChip(
                selected = selectedGroupId == group.id,
                onClick = { onSelect(group.id) },
                label = { Text(group.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandLavenderPill,
                    selectedLabelColor = BrandViolet
                )
            )
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = StatusDangerBg,
        border = BorderStroke(1.dp, StatusDangerFg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = "Error",
                tint = StatusDangerFg,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF991B1B),
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag("error_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = StatusDangerFg
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Coba", color = StatusDangerFg, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    HadirQuCard(modifier = modifier.fillMaxWidth(), contentPadding = 28.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrandLavenderPill),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BrandViolet,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun LoadingBox(
    label: String = "Memuat data...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            color = BrandViolet,
            strokeWidth = 3.dp,
            modifier = Modifier.size(34.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isLoading: Boolean = false
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = StatusDangerFg
            )
        },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = InkMuted) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = StatusDangerFg),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text(if (isLoading) "Menghapus..." else "Hapus")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Batal")
            }
        }
    )
}

/**
 * Shown on HTTP 409 IMMUTABLE_DATA per API.md §8 checklist.
 */
@Composable
fun ImmutableDeactivateDialog(
    itemName: String,
    serverMessage: String,
    onDeactivate: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = KpiAmberFg
            )
        },
        title = { Text("Tidak Dapat Dihapus", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(serverMessage, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Data historis kehadiran bersifat permanen. Sebagai gantinya, Anda dapat menonaktifkan \"$itemName\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDeactivate,
                colors = ButtonDefaults.buttonColors(containerColor = KpiAmberFg),
                modifier = Modifier.testTag("confirm_deactivate_button")
            ) {
                Text("Nonaktifkan Saja")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
