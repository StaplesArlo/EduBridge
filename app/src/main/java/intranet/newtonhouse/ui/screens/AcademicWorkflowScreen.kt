package intranet.newtonhouse.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.model.*
import intranet.newtonhouse.ui.viewmodel.AcademicWorkflowState
import intranet.newtonhouse.ui.viewmodel.AcademicWorkflowViewModel

fun Modifier.shimmerEffect(): Modifier = composed {
    var size by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val transition = rememberInfiniteTransition(label = "")
    val startOffsetX by transition.animateFloat(
        initialValue = -2 * size.width.toFloat(),
        targetValue = 2 * size.width.toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(1000)), label = ""
    )
    background(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFE2E8F0), Color(0xFFF1F5F9), Color(0xFFE2E8F0)),
            start = Offset(startOffsetX, 0f),
            end = Offset(startOffsetX + size.width.toFloat(), size.height.toFloat())
        )
    )
}

@Composable
fun AcademicWorkflowScreen(
    role: Role,
    studentId: Int,
    viewModel: AcademicWorkflowViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(role, studentId) {
        viewModel.load(role, studentId)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        when {
            state.isLoading -> {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .padding(vertical = 8.dp)
                            .shimmerEffect()
                            .background(Color.Gray, RoundedCornerShape(8.dp))
                    )
                }
            }

            state.error != null -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp
                    )
                }
            }

            else -> {
                when (role) {
                    Role.TEACHER -> TeacherMarkUpload(state, viewModel)
                    Role.HEAD_OF_DEPARTMENT -> HeadOfAcademicsApproval(state, viewModel)
                    Role.PARENT, Role.STUDENT -> ParentReportDownload(state)
                    else -> ParentReportDownload(state)
                }
            }
        }
    }
}

@Composable
private fun TeacherMarkUpload(
    state: AcademicWorkflowState,
    viewModel: AcademicWorkflowViewModel
) {
    var mark by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Capture Assessment Marks", fontWeight = FontWeight.Bold, color = Color(0xFF0B2240))
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.targetStudentName ?: "Loading...",
                onValueChange = {},
                label = { Text("Student") },
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = mark,
                onValueChange = { input -> if ((input.toIntOrNull() ?: 0) in 0..100) mark = input },
                label = { Text("Mark (0-100)") },
                modifier = Modifier.fillMaxWidth()
            )

            state.uploadFeedback?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = Color(0xFF10B981), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val value = mark.toDoubleOrNull() ?: return@Button
                    viewModel.uploadMark(state.studentId, value)
                    mark = ""
                },
                enabled = !state.isUploading && mark.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isUploading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Submit for Moderation")
                }
            }
        }
    }
}

@Composable
private fun HeadOfAcademicsApproval(
    state: AcademicWorkflowState,
    viewModel: AcademicWorkflowViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Grade 10A Mathematics", fontWeight = FontWeight.Bold)
                Text(
                    if (state.isApproved) "Approved" else "Submitted by: Mr. Smith",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = { viewModel.approveMarks() },
                enabled = !state.isApproved && !state.isUploading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text(if (state.isApproved) "Approved" else "Approve")
            }
        }
    }
}

@Composable
private fun ParentReportDownload(state: AcademicWorkflowState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = { /* Open PDF via Intent once we have reportCardId */ },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Download Term 1 Report (PDF)")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Recent Assessment Results", fontWeight = FontWeight.Bold, color = Color(0xFF0B2240))
        Spacer(modifier = Modifier.height(8.dp))

        if (state.marks.isEmpty()) {
            Text("No marks available", fontSize = 13.sp, color = Color.Gray)
        } else {
            state.marks.forEach { mark ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "${mark.subject}: ${mark.term}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            "${mark.score}",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2563EB)
                        )
                    }
                }
            }
        }
    }
}
