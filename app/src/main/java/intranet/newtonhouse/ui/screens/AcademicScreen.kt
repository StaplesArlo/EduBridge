package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.model.User
import intranet.newtonhouse.ui.theme.WebCharcoalText
import intranet.newtonhouse.ui.theme.WebDivider
import intranet.newtonhouse.ui.theme.WebSlateIcon
import intranet.newtonhouse.ui.theme.WebTealBrand
import intranet.newtonhouse.ui.viewmodel.AcademicViewModel

@Composable
fun AcademicScreen(
    user: User,
    studentId: Int,
    viewModel: AcademicViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Marks", "Assessments")

    LaunchedEffect(studentId) {
        viewModel.load(studentId)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = WebTealBrand,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        if (state.isLoading) {
            LinearProgressIndicator(color = WebTealBrand, modifier = Modifier.fillMaxWidth())
        }

        state.error?.let { err ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            ) {
                Text(
                    err,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (state.marks.isEmpty() && !state.isLoading) {
                        item { EmptyCard("No marks available") }
                    } else {
                        items(state.marks) { m ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, WebDivider),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(m.subject, fontWeight = FontWeight.Bold, color = WebCharcoalText)
                                        Text(
                                            "${m.assessmentName} (${m.assessmentType})",
                                            fontSize = 12.sp,
                                            color = WebSlateIcon
                                        )
                                    }
                                    Text(
                                        "${m.markObtained.toInt()} / ${m.totalMarks.toInt()}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = WebTealBrand
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (state.assessments.isEmpty() && !state.isLoading) {
                        item { EmptyCard("No assessments scheduled") }
                    } else {
                        items(state.assessments) { a ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, WebDivider),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(a.title, fontWeight = FontWeight.Bold, color = WebCharcoalText)
                                        Text(
                                            "${a.subject ?: ""} • ${a.type ?: ""}",
                                            fontSize = 12.sp,
                                            color = WebSlateIcon
                                        )
                                        a.dueDate?.let {
                                            Text("Due: ${it.take(10)}", fontSize = 11.sp, color = WebSlateIcon)
                                        }
                                    }
                                    Text(
                                        "${a.totalMark?.toInt() ?: 0} marks",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = WebTealBrand
                                    )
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
private fun EmptyCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, WebDivider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
            Text(message, fontSize = 13.sp, color = WebSlateIcon)
        }
    }
}
