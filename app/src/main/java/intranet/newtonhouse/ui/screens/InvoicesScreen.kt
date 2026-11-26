package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.model.User
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.InvoicesViewModel

@Composable
fun InvoicesScreen(
    user: User,
    studentId: Int,
    invoicesViewModel: InvoicesViewModel = hiltViewModel()
) {
    val invoices by invoicesViewModel.invoices.collectAsState()
    val proofMsg by invoicesViewModel.proofMsg.collectAsState()

    LaunchedEffect(studentId) {
        invoicesViewModel.loadInvoices(studentId)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Invoices & Fees",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = NewtonNavy
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (invoices.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                    Text("No invoices found.", fontSize = 13.sp, color = NewtonTextMuted)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(invoices) { inv ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "${inv.invoiceNumber} • ${inv.feeTypeName}",
                                fontWeight = FontWeight.Bold,
                                color = NewtonNavy
                            )
                            Text(
                                inv.statusName ?: "Unknown",
                                color = NewtonAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Total: R${inv.amount.toInt()} | Paid: R${inv.amountPaid.toInt()} | Bal: R${(inv.balance ?: 0.0).toInt()}",
                            fontSize = 13.sp
                        )
                        Text(
                            "Due Date: ${inv.dueDate}",
                            fontSize = 11.sp,
                            color = NewtonTextMuted
                        )

                        if ((inv.balance ?: 0.0) > 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { invoicesViewModel.uploadProofOfPayment(inv.invoiceID) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.UploadFile, contentDescription = null, tint = NewtonTealPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Upload Proof of Payment", color = NewtonTealPrimary)
                            }
                            proofMsg?.let {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(it, color = NewtonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
