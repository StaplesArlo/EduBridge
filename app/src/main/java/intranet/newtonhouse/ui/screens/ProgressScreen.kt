package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.R
import intranet.newtonhouse.ui.components.EmptyState
import intranet.newtonhouse.ui.components.ErrorState
import intranet.newtonhouse.ui.components.LoadingState
import intranet.newtonhouse.ui.components.OfflineBanner
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.ProgressViewModel
import intranet.newtonhouse.ui.viewmodel.SubjectProgress
import intranet.newtonhouse.util.NetworkHelper

fun getMarkColor(percentage: Float): Color {
    if (percentage >= 75f) {
        return NewtonGreen
    }
    if (percentage >= 50f) {
        return NewtonAmber
    }
    return NewtonRed
}

fun formatPercentage(percentage: Float): String {
    return percentage.toInt().toString() + "%"
}

fun findSelectedSubject(subjects: List<SubjectProgress>, selectedSubjectName: String?): SubjectProgress? {
    for (subject in subjects) {
        if (subject.subjectName == selectedSubjectName) {
            return subject
        }
    }

    if (subjects.isNotEmpty()) {
        return subjects[0]
    }

    return null
}

@Composable
fun ProgressScreen(
    studentId: Int,
    progressViewModel: ProgressViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by progressViewModel.state.collectAsState()

    var selectedSubjectName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(studentId) {
        progressViewModel.loadProgress(studentId, NetworkHelper.isOnline(context))
    }

    val selectedSubject = findSelectedSubject(state.subjects, selectedSubjectName)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.progress_heading),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = NewtonNavy
        )
        Text(
            text = stringResource(R.string.progress_subheading),
            fontSize = 12.sp,
            color = NewtonTextMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (state.isOffline) {
            OfflineBanner()
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.isLoading) {
            LoadingState()
        } else if (state.errorMessageId != null) {
            ErrorState(
                message = stringResource(state.errorMessageId!!),
                onRetry = { progressViewModel.loadProgress(studentId, NetworkHelper.isOnline(context)) }
            )
        } else if (state.subjects.isEmpty()) {
            EmptyState(message = stringResource(R.string.state_no_data_yet))
        } else {
            OverallAverageCard(overallAverage = state.overallAverage)

            Spacer(modifier = Modifier.height(16.dp))

            ChartCard(title = stringResource(R.string.progress_average_per_subject)) {
                SubjectBarChart(subjects = state.subjects)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ChartCard(title = stringResource(R.string.progress_over_time)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    for (subject in state.subjects) {
                        FilterChip(
                            selected = subject.subjectName == selectedSubject?.subjectName,
                            onClick = { selectedSubjectName = subject.subjectName },
                            label = { Text(subject.subjectName) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (selectedSubject != null) {
                    MarksLineChart(subject = selectedSubject)

                    Spacer(modifier = Modifier.height(8.dp))

                    for (index in selectedSubject.assessmentNames.indices) {
                        val name = selectedSubject.assessmentNames[index]
                        val percentage = selectedSubject.assessmentPercentages[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = (index + 1).toString() + ". " + name,
                                fontSize = 12.sp,
                                color = NewtonTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatPercentage(percentage),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = getMarkColor(percentage)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ChartCard(title = stringResource(R.string.progress_subject_breakdown)) {
                for (subject in state.subjects) {
                    SubjectProgressRow(subject = subject)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun OverallAverageCard(overallAverage: Float) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, NewtonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.progress_overall_average),
                    fontSize = 13.sp,
                    color = NewtonTextMuted
                )
                Text(
                    text = formatPercentage(overallAverage),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = getMarkColor(overallAverage),
                    modifier = Modifier.testTag("progress_overall_average")
                )
            }
            CircularProgressIndicator(
                progress = { overallAverage / 100f },
                color = getMarkColor(overallAverage),
                trackColor = NewtonBorder,
                strokeWidth = 6.dp,
                modifier = Modifier.size(56.dp)
            )
        }
    }
}

@Composable
fun ChartCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, NewtonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = NewtonNavy
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun SubjectBarChart(subjects: List<SubjectProgress>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .testTag("progress_bar_chart")
    ) {
        val chartWidth = size.width
        val chartHeight = size.height

        val gridLines = listOf(0f, 25f, 50f, 75f, 100f)
        for (gridValue in gridLines) {
            val y = chartHeight - (gridValue / 100f) * chartHeight
            drawLine(
                color = NewtonBorder,
                start = Offset(0f, y),
                end = Offset(chartWidth, y),
                strokeWidth = 2f
            )
        }

        val numberOfBars = subjects.size
        val spacePerBar = chartWidth / numberOfBars
        val barWidth = spacePerBar * 0.6f

        for (index in subjects.indices) {
            val subject = subjects[index]
            val barHeight = (subject.averagePercentage / 100f) * chartHeight
            val barLeft = (index * spacePerBar) + (spacePerBar - barWidth) / 2f
            val barTop = chartHeight - barHeight

            drawRoundRect(
                color = getMarkColor(subject.averagePercentage),
                topLeft = Offset(barLeft, barTop),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Row(modifier = Modifier.fillMaxWidth()) {
        for (subject in subjects) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatPercentage(subject.averagePercentage),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = getMarkColor(subject.averagePercentage)
                )
                Text(
                    text = subject.subjectName,
                    fontSize = 10.sp,
                    color = NewtonTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun MarksLineChart(subject: SubjectProgress) {
    val percentages = subject.assessmentPercentages

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .testTag("progress_line_chart")
    ) {
        val chartWidth = size.width
        val chartHeight = size.height

        val gridLines = listOf(0f, 50f, 100f)
        for (gridValue in gridLines) {
            val y = chartHeight - (gridValue / 100f) * chartHeight
            drawLine(
                color = NewtonBorder,
                start = Offset(0f, y),
                end = Offset(chartWidth, y),
                strokeWidth = 2f
            )
        }

        if (percentages.isEmpty()) {
            return@Canvas
        }

        val points = mutableListOf<Offset>()
        for (index in percentages.indices) {
            var x = chartWidth / 2f
            if (percentages.size > 1) {
                x = (index.toFloat() / (percentages.size - 1).toFloat()) * chartWidth
            }
            val y = chartHeight - (percentages[index] / 100f) * chartHeight
            points.add(Offset(x, y))
        }

        val linePath = Path()
        linePath.moveTo(points[0].x, points[0].y)
        for (index in 1 until points.size) {
            linePath.lineTo(points[index].x, points[index].y)
        }

        drawPath(
            path = linePath,
            color = WebTealBrand,
            style = Stroke(width = 6f)
        )

        for (index in points.indices) {
            drawCircle(
                color = getMarkColor(percentages[index]),
                radius = 10f,
                center = points[index]
            )
            drawCircle(
                color = Color.White,
                radius = 4f,
                center = points[index]
            )
        }
    }
}

@Composable
fun SubjectProgressRow(subject: SubjectProgress) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = subject.subjectName,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = NewtonTextDark,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatPercentage(subject.averagePercentage),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = getMarkColor(subject.averagePercentage)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { subject.averagePercentage / 100f },
            color = getMarkColor(subject.averagePercentage),
            trackColor = NewtonBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
    }
}
