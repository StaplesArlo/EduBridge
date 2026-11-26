package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.dto.CreateStudentWithParentRequest
import intranet.newtonhouse.ui.viewmodel.AdminViewModel
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnrolmentScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    // --- STUDENT STATE ---
    var firstname by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2010-01-01") }
    var classID by remember { mutableStateOf("9") }
    var gradeID by remember { mutableStateOf("3") }
    var studentIdNumber by remember { mutableStateOf("") } // <-- NEW

    // --- PARENT STATE ---
    var parentFirstname by remember { mutableStateOf("") }
    var parentLastname by remember { mutableStateOf("") }
    var parentEmail by remember { mutableStateOf("") }
    var parentUsername by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var parentIdNumber by remember { mutableStateOf("") } // <-- NEW

    // --- ADDRESS STATE ---
    var addressLine1 by remember { mutableStateOf("") }
    var suburb by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("") }
    var postalCode by remember { mutableStateOf("") }

    LaunchedEffect(state.enrolFeedback) {
        if (state.enrolFeedback != null) {
            kotlinx.coroutines.delay(1500.milliseconds)
            viewModel.resetFeedback()
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enrol New Student") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetFeedback()
                        onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- STUDENT DETAILS ---
            Text("Student Details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(value = firstname, onValueChange = { firstname = it }, label = { Text("First Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = lastname, onValueChange = { lastname = it }, label = { Text("Last Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Student Email *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("DOB (YYYY-MM-DD) *") }, modifier = Modifier.fillMaxWidth())

            // STUDENT ID NUMBER
            OutlinedTextField(
                value = studentIdNumber,
                onValueChange = { studentIdNumber = it },
                label = { Text("Student ID Number (13 digits)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = classID, onValueChange = { classID = it }, label = { Text("Class ID *") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = gradeID, onValueChange = { gradeID = it }, label = { Text("Grade ID *") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- PARENT DETAILS ---
            Text("Parent / Guardian Details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(value = parentFirstname, onValueChange = { parentFirstname = it }, label = { Text("Parent First Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = parentLastname, onValueChange = { parentLastname = it }, label = { Text("Parent Last Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = parentEmail, onValueChange = { parentEmail = it }, label = { Text("Parent Email *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = parentUsername, onValueChange = { parentUsername = it }, label = { Text("Parent Username *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = parentPhone, onValueChange = { parentPhone = it }, label = { Text("Parent Phone") }, modifier = Modifier.fillMaxWidth())

            // PARENT ID NUMBER
            OutlinedTextField(
                value = parentIdNumber,
                onValueChange = { parentIdNumber = it },
                label = { Text("Parent ID Number (13 digits)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- ADDRESS DETAILS ---
            Text("Home Address Details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(value = addressLine1, onValueChange = { addressLine1 = it }, label = { Text("Address Line 1 *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = suburb, onValueChange = { suburb = it }, label = { Text("Suburb *") }, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City *") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = province, onValueChange = { province = it }, label = { Text("Province *") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = postalCode, onValueChange = { postalCode = it }, label = { Text("Postal Code *") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))

            // --- FEEDBACK ---
            if (state.error != null) {
                Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            // --- SUBMIT ---
            if (state.isEnrolling) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = {
                        val request = CreateStudentWithParentRequest(
                            firstname = firstname,
                            lastname = lastname,
                            email = email,
                            password = "Student@123",
                            dob = dob,
                            enrolmentDate = "2026-01-15",
                            classID = classID.toIntOrNull() ?: 9,
                            gradeID = gradeID.toIntOrNull() ?: 3,

                            // Send null if blank to bypass the 13-digit C# Regex!
                            idNumber = studentIdNumber.ifBlank { null },

                            // Parent Details
                            parentFirstname = parentFirstname,
                            parentLastname = parentLastname,
                            parentEmail = parentEmail,
                            parentUsername = parentUsername,
                            parentPassword = "Parent@123",
                            parentPhone = parentPhone,
                            parentIDNumber =  parentIdNumber.ifBlank { null },
                            parentRelationship = "Guardian",

                            // Address Details
                            parentAddressLine1 = addressLine1,
                            parentAddressSuburb = suburb,
                            parentAddressCity = city,
                            parentAddressProvince = province,
                            parentAddressPostalCode = postalCode
                        )
                        viewModel.enrolStudent(request)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Enrol Student & Parent", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}