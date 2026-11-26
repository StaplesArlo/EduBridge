package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.dto.CreateStudentWithParentRequest
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.AdminViewModel
import java.time.LocalDate

@Composable
fun AdminScreen(
    viewModel: AdminViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    //Enrol Student fields
    var firstname by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }              // yyyy-MM-dd
    var classId by remember { mutableStateOf("") }          // Int
    var gradeId by remember { mutableStateOf("") }          // Int?
    var parentFirstname by remember { mutableStateOf("") }
    var parentLastname by remember { mutableStateOf("") }
    var parentEmail by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var parentRelationship by remember { mutableStateOf("Guardian") }
    var parentAddressLine1 by remember { mutableStateOf("") }
    var parentSuburb by remember { mutableStateOf("") }
    var parentCity by remember { mutableStateOf("") }
    var parentProvince by remember { mutableStateOf("") }
    var parentPostalCode by remember { mutableStateOf("") }

    //Assign Class Teacher fields
    var staffId by remember { mutableStateOf("") }
    var assignClassId by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Admin Console", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = NewtonNavy)
        Spacer(modifier = Modifier.height(12.dp))

        // ── ENROL STUDENT ──
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Enrol New Student", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NewtonNavy)
                Spacer(modifier = Modifier.height(12.dp))

                // Student
                AdminTextField("First Name", firstname, { firstname = it }, state.isEnrolling)
                AdminTextField("Last Name", lastname, { lastname = it }, state.isEnrolling)
                AdminTextField("Email", email, { email = it }, state.isEnrolling, KeyboardType.Email)
                AdminTextField("ID Number (13 digits)", idNumber, { idNumber = it }, state.isEnrolling, KeyboardType.Number)
                AdminTextField("Date of Birth (yyyy-MM-dd)", dob, { dob = it }, state.isEnrolling)
                AdminTextField("Class ID", classId, { if (it.all(Char::isDigit)) classId = it }, state.isEnrolling, KeyboardType.Number)
                AdminTextField("Grade ID (optional)", gradeId, { if (it.all(Char::isDigit)) gradeId = it }, state.isEnrolling, KeyboardType.Number)

                Spacer(modifier = Modifier.height(12.dp))
                Text("Parent / Guardian", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = NewtonNavy)
                Spacer(modifier = Modifier.height(8.dp))

                AdminTextField("Parent First Name", parentFirstname, { parentFirstname = it }, state.isEnrolling)
                AdminTextField("Parent Last Name", parentLastname, { parentLastname = it }, state.isEnrolling)
                AdminTextField("Parent Email", parentEmail, { parentEmail = it }, state.isEnrolling, KeyboardType.Email)
                AdminTextField("Parent Phone", parentPhone, { parentPhone = it }, state.isEnrolling, KeyboardType.Phone)
                AdminTextField("Relationship", parentRelationship, { parentRelationship = it }, state.isEnrolling)
                AdminTextField("Address Line 1", parentAddressLine1, { parentAddressLine1 = it }, state.isEnrolling)
                AdminTextField("Suburb", parentSuburb, { parentSuburb = it }, state.isEnrolling)
                AdminTextField("City", parentCity, { parentCity = it }, state.isEnrolling)
                AdminTextField("Province", parentProvince, { parentProvince = it }, state.isEnrolling)
                AdminTextField("Postal Code", parentPostalCode, { parentPostalCode = it }, state.isEnrolling, KeyboardType.Number)

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val request = CreateStudentWithParentRequest(
                            firstname = firstname.trim(),
                            lastname = lastname.trim(),
                            email = email.trim(),
                            password = "Student@123",
                            dob = dob.trim().ifBlank { "2010-01-01" },
                            enrolmentDate = LocalDate.now().toString(),
                            classID = classId.toIntOrNull() ?: 1,
                            gradeID = gradeId.toIntOrNull(),
                            idNumber = idNumber.trim().takeIf { it.isNotBlank() },
                            parentFirstname = parentFirstname.trim(),
                            parentLastname = parentLastname.trim(),
                            parentEmail = parentEmail.trim(),
                            parentPassword = "Parent@123",
                            parentPhone = parentPhone.trim(),
                            parentRelationship = parentRelationship.trim().ifBlank { "Guardian" },
                            parentAddressLine1 = parentAddressLine1.trim(),
                            parentAddressSuburb = parentSuburb.trim(),
                            parentAddressCity = parentCity.trim(),
                            parentAddressProvince = parentProvince.trim(),
                            parentAddressPostalCode = parentPostalCode.trim()
                        )
                        viewModel.enrolStudent(request)
                    },
                    enabled = !state.isEnrolling &&
                            firstname.isNotBlank() &&
                            lastname.isNotBlank() &&
                            email.isNotBlank() &&
                            parentEmail.isNotBlank() &&
                            parentFirstname.isNotBlank() &&
                            parentLastname.isNotBlank() &&
                            parentPhone.isNotBlank() &&
                            parentAddressLine1.isNotBlank() &&
                            parentSuburb.isNotBlank() &&
                            parentCity.isNotBlank() &&
                            parentProvince.isNotBlank() &&
                            parentPostalCode.isNotBlank() &&
                            classId.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NewtonNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isEnrolling) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Enrol Student & Assign Subjects")
                    }
                }

                state.enrolFeedback?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = NewtonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── ASSIGN CLASS TEACHER ──
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Assign Class Teacher", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NewtonNavy)
                Spacer(modifier = Modifier.height(12.dp))

                AdminTextField("Staff ID", staffId, { if (it.all(Char::isDigit)) staffId = it }, state.isAssigning, KeyboardType.Number)
                AdminTextField("Class ID", assignClassId, { if (it.all(Char::isDigit)) assignClassId = it }, state.isAssigning, KeyboardType.Number)

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val sid = staffId.toIntOrNull() ?: return@Button
                        val cid = assignClassId.toIntOrNull() ?: return@Button
                        viewModel.assignClassTeacher(sid, cid)
                    },
                    enabled = !state.isAssigning &&
                            staffId.isNotBlank() &&
                            assignClassId.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NewtonTealPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isAssigning) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Assign Class Teacher")
                    }
                }

                state.assignFeedback?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = NewtonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ── GLOBAL ERROR ──
        state.error?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun AdminTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}
