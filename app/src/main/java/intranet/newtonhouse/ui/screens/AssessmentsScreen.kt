package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.model.*
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.AcademicWorkflowViewModel

@Composable
fun AssessmentsScreen(
    user: User,
    studentId: Int,
    viewModel: AcademicWorkflowViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isHod = user.role == Role.HEAD_OF_DEPARTMENT || user.role == Role.ADMIN
    var markValue by remember {mutableStateOf("")}

    LaunchedEffect(studentId) {
        viewModel.load(user.role, studentId)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Marks Moderation",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = NewtonNavy
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    if (isHod) "Head of Academics: Mark Moderation"
                    else "Teacher: Upload Assessment Marks",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = NewtonNavy
                )
                Text(
                    if (isHod) "Approve pending teacher marks for parent portal."
                    else "Marks require HOD approval before parents view them.",
                    fontSize = 11.sp,
                    color = NewtonTextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = markValue,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.toDoubleOrNull()?.let { it in 0.0..100.0 } == true) {
                            markValue = input
                        }
                    },
                    label = { Text("Enter Mark (0 - 100)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = !isHod && !state.isUploading,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (isHod) {
                    Button(
                        onClick = { viewModel.approveMarks() },
                        enabled = !state.isApproved && !state.isUploading,
                        colors = ButtonDefaults.buttonColors(containerColor = NewtonNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isApproved) "Approved" else "Approve & Publish Marks")
                    }
                } else {
                    Button(
                        onClick = {
                            val m = markValue.toDoubleOrNull() ?: return@Button
                            viewModel.uploadMark(studentId, m)
                            markValue = ""
                        },
                        enabled = !state.isUploading && markValue.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = NewtonNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isUploading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Upload Marks for Moderation")
                        }
                    }
                }

                state.uploadFeedback?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = NewtonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                state.error?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = NewtonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
