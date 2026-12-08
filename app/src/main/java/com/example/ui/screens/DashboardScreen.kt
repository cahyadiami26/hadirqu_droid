package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Attendance
import com.example.data.model.User
import com.example.data.repository.HadirQuRepository
import com.example.ui.AppRoute
import com.example.ui.components.AttendanceStatusPill
import com.example.ui.components.AttendanceTrendChartCard
import com.example.ui.components.BarDatum
import com.example.ui.components.ErrorBanner
import com.example.ui.components.HadirQuCard
import com.example.ui.components.InitialAvatar
import com.example.ui.components.KpiStatCard
import com.example.ui.components.LoadingBox
import com.example.ui.components.RoundedBarChartCard
import com.example.ui.components.TapTypePill
import com.example.ui.components.TrendPoint
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.HadirQuHeroBrush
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
import com.example.ui.theme.StatusDangerFg
import com.example.util.DateUtils
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import java.util.Date

private data class DashboardMetrics(
    val activeGroups: Int = 0,
    val totalAdmins: Int = 0,
    val activeMembers: Int = 0,
    val activeTerminals: Int = 0,
    val presentToday: Int = 0,
    val lateToday: Int = 0,
    val trendPoints: List<TrendPoint> = emptyList(),
    val barData: List<BarDatum> = emptyList(),
    val recentAttendance: List<Attendance> = emptyList()
)

@Composable
fun DashboardScreen(
    user: User,
    repository: HadirQuRepository,
    refreshSignal: Int,
    onNavigate: (AppRoute) -> Unit,
    onGroupsUpdated: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var metrics by remember { mutableStateOf(DashboardMetrics()) }
    var localRetry by remember { mutableIntStateOf(0) }

    // Live ticking clock matching the HadirQu banner widget
    var clockText by remember { mutableStateOf(DateUtils.formatClock()) }
    var dateText by remember { mutableStateOf(DateUtils.formatIndonesianDate()) }
    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            clockText = DateUtils.formatClock(now)
            dateText = DateUtils.formatIndonesianDate(now)
            delay(1000L)
        }
    }

    LaunchedEffect(user.id, user.role, refreshSignal, localRetry) {
        isLoading = true
        errorMessage = null
        val days = DateUtils.lastNDays(7)
        val fromIso = days.first().first
        val toIso = days.last().first

        try {
            coroutineScope {
                val groupsDef = async { repository.getGroups() }
                val membersDef = async { repository.getMembers() }
                val attDef = async { repository.getAttendance(from = fromIso, to = toIso, limit = 1000) }
                val adminsDef = if (user.isSuperAdmin) async { repository.getAdmins() } else null
                val terminalsDef = if (!user.isSuperAdmin) async { repository.getTerminals() } else null

                val groupsRes = groupsDef.await()
                val membersRes = membersDef.await()
                val attRes = attDef.await()
                val adminsRes = adminsDef?.await()
                val terminalsRes = terminalsDef?.await()

                val firstError = listOfNotNull(
                    groupsRes.exceptionOrNull(),
                    membersRes.exceptionOrNull(),
                    attRes.exceptionOrNull(),
                    adminsRes?.exceptionOrNull(),
                    terminalsRes?.exceptionOrNull()
                ).firstOrNull()

                if (groupsRes.isFailure && membersRes.isFailure && attRes.isFailure) {
                    errorMessage = firstError?.message ?: "Gagal memuat data dashboard."
                } else {
                    if (groupsRes.isSuccess) onGroupsUpdated()
                    val groups = groupsRes.getOrDefault(emptyList())
                    val members = membersRes.getOrDefault(emptyList())
                    val attendance = attRes.getOrDefault(null)?.attendance.orEmpty()
                    val admins = adminsRes?.getOrDefault(emptyList()).orEmpty()
                    val terminals = terminalsRes?.getOrDefault(emptyList()).orEmpty()

                    val todayMasuk = attendance.filter {
                        it.tapDate.startsWith(toIso) && it.tapType.equals("masuk", ignoreCase = true)
                    }
                    val presentToday = todayMasuk.count {
                        it.status.equals("hadir", ignoreCase = true) ||
                            it.status.equals("terlambat", ignoreCase = true)
                    }
                    val lateToday = todayMasuk.count {
                        it.status.equals("terlambat", ignoreCase = true)
                    }

                    val masukByDate = attendance
                        .filter { it.tapType.equals("masuk", ignoreCase = true) }
                        .groupingBy { it.tapDate.take(10) }
                        .eachCount()

                    val trend = days.map { (iso, label) ->
                        TrendPoint(isoDate = iso, label = label, count = masukByDate[iso] ?: 0)
                    }

                    val bars = if (user.isSuperAdmin) {
                        val memberCountByGroup = members.groupingBy { it.groupId }.eachCount()
                        groups.take(6).map { g ->
                            BarDatum(
                                label = g.name,
                                count = memberCountByGroup[g.id] ?: 0,
                                color = BrandViolet
                            )
                        }
                    } else {
                        val todayAll = attendance.filter { it.tapDate.startsWith(toIso) }
                        listOf(
                            BarDatum(
                                label = "Tepat Waktu",
                                count = todayAll.count {
                                    it.tapType.equals("masuk", true) && it.status.equals("hadir", true)
                                },
                                color = KpiGreenFg
                            ),
                            BarDatum(
                                label = "Terlambat",
                                count = lateToday,
                                color = KpiAmberFg
                            ),
                            BarDatum(
                                label = "Pulang",
                                count = todayAll.count { it.tapType.equals("pulang", true) },
                                color = BrandViolet
                            ),
                            BarDatum(
                                label = "Pulang Cepat",
                                count = todayAll.count { it.status.equals("pulang_cepat", true) },
                                color = StatusDangerFg
                            )
                        )
                    }

                    metrics = DashboardMetrics(
                        activeGroups = groups.count { it.active },
                        totalAdmins = admins.count { it.active },
                        activeMembers = members.count { it.active },
                        activeTerminals = terminals.count { it.active },
                        presentToday = presentToday,
                        lateToday = lateToday,
                        trendPoints = trend,
                        barData = bars,
                        recentAttendance = attendance.take(6)
                    )
                    if (firstError != null) {
                        errorMessage = firstError.message
                    }
                }
            }
        } catch (e: Exception) {
            errorMessage = e.message ?: "Gagal memuat dashboard."
        } finally {
            isLoading = false
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Signature Hero Welcome Banner (with live clock & role pill)
            item {
                DashboardHeroBanner(
                    user = user,
                    clockText = clockText,
                    dateText = dateText,
                    isWide = isWide
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    ErrorBanner(
                        message = errorMessage.orEmpty(),
                        onRetry = { localRetry++ }
                    )
                }
            }

            if (isLoading && metrics.trendPoints.isEmpty()) {
                item {
                    LoadingBox("Memuat ringkasan presensi...")
                }
            } else {
                // 2. 4 KPI Stat Cards (2x2 on mobile, 4-column row on tablet)
                item {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KpiCardPrimary(user, metrics, Modifier.weight(1f), onNavigate)
                            KpiCardSecondary(user, metrics, Modifier.weight(1f), onNavigate)
                            KpiCardPresent(metrics, Modifier.weight(1f), onNavigate)
                            KpiCardLate(metrics, Modifier.weight(1f), onNavigate)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KpiCardPrimary(user, metrics, Modifier.weight(1f), onNavigate)
                                KpiCardSecondary(user, metrics, Modifier.weight(1f), onNavigate)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KpiCardPresent(metrics, Modifier.weight(1f), onNavigate)
                                KpiCardLate(metrics, Modifier.weight(1f), onNavigate)
                            }
                        }
                    }
                }

                // 3. Charts Row (Spline Area + Rounded Bar matching screenshot)
                item {
                    val barTitle = if (user.isSuperAdmin) "Anggota per Group" else "Status Presensi Hari Ini"
                    val barSubtitle = if (user.isSuperAdmin) {
                        "Perbandingan jumlah anggota"
                    } else {
                        "Distribusi tap hari ini"
                    }
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            AttendanceTrendChartCard(
                                points = metrics.trendPoints,
                                modifier = Modifier.weight(1.85f)
                            )
                            RoundedBarChartCard(
                                bars = metrics.barData,
                                title = barTitle,
                                subtitle = barSubtitle,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            AttendanceTrendChartCard(points = metrics.trendPoints)
                            RoundedBarChartCard(
                                bars = metrics.barData,
                                title = barTitle,
                                subtitle = barSubtitle
                            )
                        }
                    }
                }

                // 4. Recent Attendance Activity
                item {
                    HadirQuCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Aktivitas Tap Terbaru",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Presensi terakhir 7 hari ini",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            TextButton(onClick = { onNavigate(AppRoute.REKAP) }) {
                                Text("Lihat Semua", color = BrandViolet, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        if (metrics.recentAttendance.isEmpty()) {
                            Text(
                                text = "Belum ada tap presensi dalam 7 hari terakhir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            metrics.recentAttendance.forEachIndexed { idx, att ->
                                if (idx > 0) {
                                    HorizontalDivider(color = BorderSoft, thickness = 0.8.dp)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    InitialAvatar(
                                        initial = att.memberName.firstOrNull()?.toString() ?: "A",
                                        size = 36.dp,
                                        bgColor = BrandIndigo
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = att.memberName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${DateUtils.formatIsoToDisplay(att.tapDate)} • ${att.timeOnly}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMono,
                                            color = InkMuted
                                        )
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
    }
}

@Composable
private fun DashboardHeroBanner(
    user: User,
    clockText: String,
    dateText: String,
    isWide: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HadirQuHeroBrush)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = size.height * 0.72f,
                    center = Offset(size.width * 0.85f, size.height * 1.05f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.height * 0.45f,
                    center = Offset(size.width * 0.98f, size.height * 0.18f)
                )
            }
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GreetingTextBlock(user, Modifier.weight(1f))
                Spacer(Modifier.width(16.dp))
                ClockGlassWidget(clockText, dateText, user.isSuperAdmin, alignEnd = true)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GreetingTextBlock(user, Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = clockText,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                    RoleGlassBadge(user.isSuperAdmin)
                }
            }
        }
    }
}

@Composable
private fun GreetingTextBlock(user: User, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Halo, ${user.displayName}! 👋",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White
        )
        Text(
            text = if (user.isSuperAdmin) {
                "Pantau seluruh aktivitas presensi group Anda dari satu tempat."
            } else {
                "Pantau kehadiran anggota dan status terminal group Anda hari ini."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun ClockGlassWidget(
    clockText: String,
    dateText: String,
    isSuperAdmin: Boolean,
    alignEnd: Boolean
) {
    Column(
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = clockText,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
        RoleGlassBadge(isSuperAdmin)
    }
}

@Composable
private fun RoleGlassBadge(isSuperAdmin: Boolean) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isSuperAdmin) "Superadmin" else "Admin Group",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
        }
    }
}

@Composable
private fun KpiCardPrimary(
    user: User,
    metrics: DashboardMetrics,
    modifier: Modifier,
    onNavigate: (AppRoute) -> Unit
) {
    if (user.isSuperAdmin) {
        KpiStatCard(
            label = "Group Aktif",
            value = metrics.activeGroups.toString(),
            icon = Icons.Outlined.Apartment,
            iconBg = KpiPurpleBg,
            iconTint = KpiPurpleFg,
            modifier = modifier,
            onClick = { onNavigate(AppRoute.GROUPS) }
        )
    } else {
        KpiStatCard(
            label = "Anggota Aktif",
            value = metrics.activeMembers.toString(),
            icon = Icons.Outlined.PeopleOutline,
            iconBg = KpiPurpleBg,
            iconTint = KpiPurpleFg,
            modifier = modifier,
            onClick = { onNavigate(AppRoute.MEMBERS) }
        )
    }
}

@Composable
private fun KpiCardSecondary(
    user: User,
    metrics: DashboardMetrics,
    modifier: Modifier,
    onNavigate: (AppRoute) -> Unit
) {
    if (user.isSuperAdmin) {
        KpiStatCard(
            label = "Admin Group",
            value = metrics.totalAdmins.toString(),
            icon = Icons.Outlined.Shield,
            iconBg = KpiBlueBg,
            iconTint = KpiBlueFg,
            modifier = modifier,
            onClick = { onNavigate(AppRoute.ADMINS) }
        )
    } else {
        KpiStatCard(
            label = "Terminal Aktif",
            value = metrics.activeTerminals.toString(),
            icon = Icons.Outlined.Router,
            iconBg = KpiBlueBg,
            iconTint = KpiBlueFg,
            modifier = modifier,
            onClick = { onNavigate(AppRoute.TERMINALS) }
        )
    }
}

@Composable
private fun KpiCardPresent(
    metrics: DashboardMetrics,
    modifier: Modifier,
    onNavigate: (AppRoute) -> Unit
) {
    KpiStatCard(
        label = "Hadir Hari Ini",
        value = metrics.presentToday.toString(),
        icon = Icons.Outlined.CheckCircleOutline,
        iconBg = KpiGreenBg,
        iconTint = KpiGreenFg,
        modifier = modifier,
        onClick = { onNavigate(AppRoute.REKAP) }
    )
}

@Composable
private fun KpiCardLate(
    metrics: DashboardMetrics,
    modifier: Modifier,
    onNavigate: (AppRoute) -> Unit
) {
    KpiStatCard(
        label = "Terlambat Hari Ini",
        value = metrics.lateToday.toString(),
        icon = Icons.Outlined.AccessTime,
        iconBg = KpiAmberBg,
        iconTint = KpiAmberFg,
        modifier = modifier,
        onClick = { onNavigate(AppRoute.REKAP) }
    )
}
