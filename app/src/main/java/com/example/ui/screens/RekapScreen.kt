package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Attendance
import com.example.data.model.Group
import com.example.data.model.RekapData
import com.example.data.model.User
import com.example.data.repository.HadirQuRepository
import com.example.ui.components.AttendanceStatusPill
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GroupFilterChips
import com.example.ui.components.HadirQuCard
import com.example.ui.components.InitialAvatar
import com.example.ui.components.LoadingBox
import com.example.ui.components.MonoBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TapTypePill
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrandIndigo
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
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerFg
import com.example.util.DateUtils

private enum class DatePickTarget { TANGGAL, FROM, TO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekapScreen(
    user: User,
    groups: List<Group>,
    repository: HadirQuRepository,
    refreshSignal: Int,
    initialMemberId: Int?,
    onClearInitialMember: () -> Unit
) {
    var activeTab by remember(initialMemberId) { mutableIntStateOf(if (initialMemberId != null) 1 else 0) }
    var selectedGroupId by remember { mutableStateOf<Int?>(null) }

    // Rekap controls
    var periodeMode by remember { mutableStateOf("bulanan") } // harian, mingguan, bulanan, custom
    var selectedTanggal by remember { mutableStateOf(DateUtils.todayIso()) }
    var selectedBulan by remember { mutableStateOf(DateUtils.currentMonthIso()) }
    var fromDate by remember { mutableStateOf(DateUtils.daysAgoIso(6)) }
    var toDate by remember { mutableStateOf(DateUtils.todayIso()) }

    // Member drill-down filter for Riwayat Tap
    var filterMemberId by remember(initialMemberId) { mutableStateOf(initialMemberId) }
    var filterMemberName by remember { mutableStateOf<String?>(null) }

    var datePickerTarget by remember { mutableStateOf<DatePickTarget?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    // Rekap state
    var rekapLoading by remember { mutableStateOf(true) }
    var rekapError by remember { mutableStateOf<String?>(null) }
    var rekapData by remember { mutableStateOf<RekapData?>(null) }

    // Raw attendance state
    var attLoading by remember { mutableStateOf(true) }
    var attError by remember { mutableStateOf<String?>(null) }
    var attendanceList by remember { mutableStateOf<List<Attendance>>(emptyList()) }

    LaunchedEffect(
        activeTab, periodeMode, selectedTanggal, selectedBulan, fromDate, toDate,
        selectedGroupId, filterMemberId, refreshSignal, reloadKey
    ) {
        val gId = if (user.isSuperAdmin) selectedGroupId else null
        if (activeTab == 0) {
            rekapLoading = true
            rekapError = null
            val res = when (periodeMode) {
                "harian" -> repository.getRekap(periode = "harian", tanggal = selectedTanggal, groupId = gId)
                "mingguan" -> repository.getRekap(periode = "mingguan", tanggal = selectedTanggal, groupId = gId)
                "bulanan" -> repository.getRekap(periode = "bulanan", bulan = selectedBulan, groupId = gId)
                else -> repository.getRekap(periode = "custom", from = fromDate, to = toDate, groupId = gId)
            }
            res.onSuccess { rekapData = it }
                .onFailure { rekapError = it.message ?: "Gagal memuat rekap kehadiran." }
            rekapLoading = false
        } else {
            attLoading = true
            attError = null
            repository.getAttendance(
                from = fromDate,
                to = toDate,
                memberId = filterMemberId,
                groupId = gId,
                limit = 200
            ).onSuccess { attendanceList = it.attendance }
                .onFailure { attError = it.message ?: "Gagal memuat riwayat presensi." }
            attLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Segmented M3 TabRow
        Surface(color = Color.White) {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = Color.White,
                contentColor = BrandViolet,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = BrandViolet
                    )
                }
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Rekap Periode", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Riwayat Tap", fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (user.isSuperAdmin && groups.isNotEmpty()) {
                item {
                    GroupFilterChips(
                        groups = groups,
                        selectedGroupId = selectedGroupId,
                        onSelect = { selectedGroupId = it }
                    )
                }
            }

            if (activeTab == 0) {
                // Period selector card
                item {
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "harian" to "Harian",
                                "mingguan" to "Mingguan",
                                "bulanan" to "Bulanan",
                                "custom" to "Kustom"
                            ).forEach { (key, label) ->
                                FilterChip(
                                    selected = periodeMode == key,
                                    onClick = { periodeMode = key },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandLavenderPill,
                                        selectedLabelColor = BrandViolet
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        when (periodeMode) {
                            "bulanan" -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { selectedBulan = DateUtils.shiftMonth(selectedBulan, -1) }) {
                                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Bulan sebelumnya")
                                    }
                                    Text(
                                        text = DateUtils.formatMonthLabel(selectedBulan),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                    IconButton(onClick = { selectedBulan = DateUtils.shiftMonth(selectedBulan, 1) }) {
                                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Bulan berikutnya")
                                    }
                                }
                            }
                            "harian", "mingguan" -> {
                                OutlinedButton(
                                    onClick = { datePickerTarget = DatePickTarget.TANGGAL },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Outlined.CalendarToday, null, Modifier.size(16.dp))
                                    Spacer(Modifier.size(8.dp))
                                    Text("Tanggal acuan: ${DateUtils.formatIsoToDisplay(selectedTanggal)}")
                                }
                            }
                            else -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { datePickerTarget = DatePickTarget.FROM },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Dari: ${DateUtils.formatIsoToDisplay(fromDate)}", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { datePickerTarget = DatePickTarget.TO },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Sampai: ${DateUtils.formatIsoToDisplay(toDate)}", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        rekapData?.periode?.let { p ->
                            if (p.label.isNotBlank() && p.label != "-") {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Periode: ${p.label} (${DateUtils.formatIsoToDisplay(p.from)} - ${DateUtils.formatIsoToDisplay(p.to)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                }

                if (!rekapError.isNullOrBlank()) {
                    item { ErrorBanner(rekapError.orEmpty(), onRetry = { reloadKey++ }) }
                }

                if (rekapLoading && rekapData == null) {
                    item { LoadingBox("Memuat rekap kehadiran...") }
                } else {
                    val rows = rekapData?.rekap.orEmpty()
                    if (rows.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "Belum Ada Rekap",
                                subtitle = "Tidak ada data rekap untuk periode yang dipilih.",
                                icon = Icons.Outlined.Assessment
                            )
                        }
                    } else {
                        // Totals summary strip
                        item {
                            val totalHadir = rows.sumOf { it.jmlHadir }
                            val totalTelat = rows.sumOf { it.jmlTelat }
                            val totalPulangCepat = rows.sumOf { it.jmlPulangCepat }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MiniSummaryBox("Tepat Waktu", totalHadir, KpiGreenBg, KpiGreenFg, Modifier.weight(1f))
                                MiniSummaryBox("Terlambat", totalTelat, KpiAmberBg, KpiAmberFg, Modifier.weight(1f))
                                MiniSummaryBox("Pulang Cepat", totalPulangCepat, StatusDangerBg, StatusDangerFg, Modifier.weight(1f))
                            }
                        }

                        items(rows, key = { it.id }) { row ->
                            HadirQuCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = 14.dp,
                                onClick = {
                                    // Drill down into this member's attendance taps
                                    rekapData?.periode?.let { p ->
                                        if (p.from.isNotBlank()) fromDate = p.from.take(10)
                                        if (p.to.isNotBlank()) toDate = p.to.take(10)
                                    }
                                    filterMemberId = row.id
                                    filterMemberName = row.name
                                    activeTab = 1
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    InitialAvatar(
                                        initial = row.name.firstOrNull()?.toString() ?: "A",
                                        size = 38.dp,
                                        bgColor = BrandIndigo
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = row.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = listOfNotNull(row.employeeCode, row.division, row.position)
                                            .joinToString(" • ")
                                        if (sub.isNotBlank()) {
                                            Text(sub, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        }
                                    }
                                    Text(
                                        text = "Detail →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandViolet,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = BorderSoft, thickness = 0.8.dp)
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    RekapMetricCol("Masuk", row.jmlMasuk, InkPrimary)
                                    RekapMetricCol("Pulang", row.jmlPulang, KpiBlueFg)
                                    RekapMetricCol("Hadir", row.jmlHadir, KpiGreenFg)
                                    RekapMetricCol("Telat", row.jmlTelat, KpiAmberFg)
                                    RekapMetricCol("P. Cepat", row.jmlPulangCepat, StatusDangerFg)
                                }
                            }
                        }
                    }
                }
            } else {
                // Riwayat Tap controls
                item {
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { datePickerTarget = DatePickTarget.FROM },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Dari: ${DateUtils.formatIsoToDisplay(fromDate)}", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { datePickerTarget = DatePickTarget.TO },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Sampai: ${DateUtils.formatIsoToDisplay(toDate)}", fontSize = 12.sp)
                            }
                        }
                        if (filterMemberId != null) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusPill(
                                    text = "Filter: ${filterMemberName ?: "Anggota #$filterMemberId"}",
                                    bgColor = BrandLavenderPill,
                                    fgColor = BrandViolet
                                )
                                IconButton(
                                    onClick = {
                                        filterMemberId = null
                                        filterMemberName = null
                                        onClearInitialMember()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Outlined.Close, "Hapus filter anggota", Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                if (!attError.isNullOrBlank()) {
                    item { ErrorBanner(attError.orEmpty(), onRetry = { reloadKey++ }) }
                }

                if (attLoading && attendanceList.isEmpty()) {
                    item { LoadingBox("Memuat riwayat presensi...") }
                } else if (attendanceList.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "Belum Ada Riwayat Tap",
                            subtitle = "Tidak ada data kehadiran pada rentang tanggal ini.",
                            icon = Icons.Outlined.History
                        )
                    }
                } else {
                    items(attendanceList, key = { it.id }) { att ->
                        HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InitialAvatar(
                                    initial = att.memberName.firstOrNull()?.toString() ?: "A",
                                    size = 38.dp,
                                    bgColor = BrandIndigo
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = att.memberName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${DateUtils.formatIsoToDisplay(att.tapDate)} • ${att.timeOnly}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = JetBrainsMono,
                                        color = InkMuted
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (!att.hwid.isNullOrBlank()) {
                                            MonoBadge(att.hwid, prefix = "HWID", bgColor = KpiBlueBg, fgColor = KpiBlueFg)
                                        }
                                        if (!att.rfid.isNullOrBlank()) {
                                            MonoBadge(att.rfid)
                                        }
                                    }
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TapTypePill(att.tapType)
                                    AttendanceStatusPill(att.status)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    datePickerTarget?.let { target ->
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { datePickerTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val iso = DateUtils.millisToIso(millis)
                            when (target) {
                                DatePickTarget.TANGGAL -> selectedTanggal = iso
                                DatePickTarget.FROM -> fromDate = iso
                                DatePickTarget.TO -> toDate = iso
                            }
                        }
                        datePickerTarget = null
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { datePickerTarget = null }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun MiniSummaryBox(
    label: String,
    count: Int,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = fg
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RekapMetricCol(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = color
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
    }
}
