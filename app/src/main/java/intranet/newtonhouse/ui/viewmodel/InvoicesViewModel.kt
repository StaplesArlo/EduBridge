package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.InvoiceDto
import intranet.newtonhouse.data.repository.PaymentsRepo
import intranet.newtonhouse.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InvoicesViewModel @Inject constructor(
    private val paymentsRepo: PaymentsRepo
) : ViewModel() {

    private val _invoices = MutableStateFlow<List<InvoiceDto>>(emptyList())
    val invoices: StateFlow<List<InvoiceDto>> = _invoices

    private val _proofMsg = MutableStateFlow<String?>(null)
    val proofMsg: StateFlow<String?> = _proofMsg

    fun loadInvoices(studentId: Int) {
        viewModelScope.launch {
            when (val result = paymentsRepo.getInvoices(studentId)) {
                is Resource.Success -> _invoices.value = result.data
                else -> _invoices.value = emptyList()
            }
        }
    }

    fun uploadProofOfPayment(invoiceId: Int) {
        _proofMsg.value = "Proof of payment submitted for invoice #$invoiceId"
    }
}
