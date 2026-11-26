package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import intranet.newtonhouse.data.remote.model.*
import intranet.newtonhouse.ui.components.EventScheduleRow
import intranet.newtonhouse.ui.components.KpiSummaryCard
import intranet.newtonhouse.ui.components.SubjectGradeRow
import intranet.newtonhouse.ui.theme.NewtonNavy
import intranet.newtonhouse.ui.theme.NewtonTealPrimary
import intranet.newtonhouse.ui.viewmodel.DashboardUiState
import kotlin.collections.isNotEmpty
import kotlin.collections.take

@Composable
fun RoleBasedDashboardScreen(
    user: User,
    state: DashboardUiState,
    selectedChild: Student?,
    onSelectChild: (Student) -> Unit,
    onNavigate: (String) -> Unit
) {
    val role = user.role
    val isParent = role == Role.PARENT
    val isTeacher = role == Role.TEACHER
    val isHead = role == Role.HEAD_OF_DEPARTMENT
    val isAdmin = role == Role.ADMIN
    val isStudent = role == Role.STUDENT

    var showChildDropdown by remember { mutableStateOf(false) }

    val primaryNavy = NewtonNavy
    val secondaryTeal = NewtonTealPrimary
    val cardBorderColor = Color(0xFFE2E8F0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // ─────────────────────────────────────────────
        // 1. GRADIENT WELCOME BANNER
        // ─────────────────────────────────────────────
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(primaryNavy, secondaryTeal)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Welcome, ${user.name}",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    isStudent -> "Student Portal"
                                    isParent -> "Parent Portal • Linked Enrolments"
                                    isTeacher -> "Teacher Portal"
                                    isHead -> "Academic Leadership Console"
                                    isAdmin -> "Administrator Control Center"
                                    else -> "Role: ${role.name}"
                                },
                                color = Color(0xFFBAE6FD),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Surface(
                        color = when {
                            isAdmin -> Color(0xFFEF4444)
                            isHead -> Color(0xFF8B5CF6)
                            isTeacher -> Color(0xFF10B981)
                            isParent -> Color(0xFF2563EB)
                            else -> Color(0xFFF59E0B)
                        },
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = role.name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Parent Multi-Child Switcher
                if (isParent && state.children.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box {
                        OutlinedButton(
                            onClick = { showChildDropdown = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Viewing: ${selectedChild?.name ?: "Select child"} (${selectedChild?.grade ?: ""})",
                                fontSize = 12.sp
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = showChildDropdown,
                            onDismissRequest = { showChildDropdown = false }
                        ) {
                            state.children.forEach { child ->
                                DropdownMenuItem(
                                    text = { Text("${child.name} (${child.grade})") },
                                    onClick = {
                                        onSelectChild(child)
                                        showChildDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
                // Admin Enrolment Button
                if (isAdmin) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onNavigate("enrolment") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = NewtonNavy
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("➕ Enrol New Student", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ─────────────────────────────────────────────
        // 2. KPI SUMMARY ROW (driven by real state)
        // ─────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiSummaryCard(
                modifier = Modifier.weight(1f),
                title = "Average",
                value = "${"%.1f".format(state.stats.overallAverage)}%",
                subtext = "Overall",
                icon = Icons.Default.Star,
                accentColor = Color(0xFFF59E0B)
            )
            KpiSummaryCard(
                modifier = Modifier.weight(1f),
                title = "Attendance",
                value = "${"%.1f".format(state.stats.attendanceRate)}%",
                subtext = "This term",
                icon = Icons.Default.CheckCircle,
                accentColor = Color(0xFF10B981)
            )
            KpiSummaryCard(
                modifier = Modifier.weight(1f),
                title = "Notices",
                value = "${state.stats.unreadNotices} new",
                subtext = "Unread",
                icon = Icons.Default.Campaign,
                accentColor = Color(0xFF2563EB)
            )
            KpiSummaryCard(
                modifier = Modifier.weight(1f),
                title = if (isParent) "Children" else "Students",
                value = "${state.stats.students}",
                subtext = "Enrolled",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                accentColor = Color(0xFFEF4444)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ─────────────────────────────────────────────
        // 3. SUBJECT BREAKDOWN (from real marks)
        // ─────────────────────────────────────────────
        if (state.subjectBreakdown.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, cardBorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = secondaryTeal, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Performance Overview",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1E293B)
                            )
                        }
                        Text(
                            text = "View Details",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2563EB),
                            modifier = Modifier.clickable { onNavigate("academic") }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    state.subjectBreakdown.entries.take(4).forEach { (subject, avg) ->
                        SubjectGradeRow(
                            subject = subject,
                            percentageText = "${"%.0f".format(avg)}%",
                            progressFraction = (avg / 100.0).toFloat(),
                            progressColor = when {
                                avg >= 80 -> Color(0xFF10B981)
                                avg >= 70 -> Color(0xFF2563EB)
                                avg >= 60 -> Color(0xFF0D6E7E)
                                else -> Color(0xFFF59E0B)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // ─────────────────────────────────────────────
        // 4. UPCOMING SCHEDULE
        // ─────────────────────────────────────────────
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, cardBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = primaryNavy, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Upcoming Schedule & Key Dates", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                    }
                    Text(
                        text = "Notices",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2563EB),
                        modifier = Modifier.clickable { onNavigate("notices") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (state.recentNotices.isEmpty()) {
                    Text("No upcoming events", fontSize = 12.sp, color = Color(0xFF64748B))
                } else {
                    state.recentNotices.take(3).forEach { notice ->
                        EventScheduleRow(
                            title = notice.title,
                            subtitle = notice.publishedAt.toString().take(10),
                            tag = notice.audienceRole ?: "General"
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F5F9))
                    }
                }
            }
        }
    }
}
