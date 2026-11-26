package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.dto.ConsentCurrentDto
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.FormsViewModel

@Composable
fun FormsScreen(
    studentId: Int,
    viewModel: FormsViewModel = hiltViewModel()
) {
    val consents by viewModel.consents.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    LaunchedEffect(studentId) {
        viewModel.loadConsents(studentId)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Consent Forms",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = WebCharcoalText
            )
            Text(
                "Review and sign required consent forms",
                fontSize = 12.sp,
                color = WebSlateIcon
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (isLoading) {
            item { LinearProgressIndicator(color = WebTealBrand, modifier = Modifier.fillMaxWidth()) }
        }

        if (error != null) {
            item {
                Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = error!!,
                        color = NewtonRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (statusMessage != null) {
            item {
                Surface(color = Color(0xFFE5F4F7), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = statusMessage!!,
                        color = WebTealBrand,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        items(consents) { form ->
            ConsentCard(
                form = form,
                onSign = { viewModel.signConsent(studentId, form.consentTypeID) }
            )
        }

        if (!isLoading && consents.isEmpty() && error == null) {
            item {
                Text(
                    "No consent forms available for this student.",
                    color = WebSlateIcon,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ConsentCard(
    form: ConsentCurrentDto,
    onSign: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, WebDivider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        form.consentName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = WebCharcoalText
                    )
                    Text(
                        "Code: ${form.consentCode}",
                        fontSize = 12.sp,
                        color = WebSlateIcon
                    )
                }
                Surface(
                    color = if (form.isSigned == true) Color(0xFFECFDF5) else Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (form.isSigned == true) "Signed" else "Pending",
                        color = if (form.isSigned == true) NewtonGreen else NewtonAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Required: ${if (form.isRequired) "Yes" else "No"}",
                fontSize = 12.sp,
                color = WebSlateIcon
            )

            if (form.isSigned != true) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onSign,
                    colors = ButtonDefaults.buttonColors(containerColor = WebTealBrand),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign Form", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}