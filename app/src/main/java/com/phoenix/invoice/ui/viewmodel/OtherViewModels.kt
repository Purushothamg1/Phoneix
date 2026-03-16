package com.phoenix.invoice.ui.viewmodel

import android.content.Context
import androidx.lifecycle.*
import com.phoenix.invoice.data.db.entities.CompanyProfile
import com.phoenix.invoice.data.db.entities.Invoice
import com.phoenix.invoice.data.repository.InvoiceRepository
import com.phoenix.invoice.pdf.PdfGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// DASHBOARD VIEW MODEL
// ─────────────────────────────────────────────────────────────────────────────

data class DashboardStats(
    val totalInvoices:  Int    = 0,
    val totalRevenue:   Double = 0.0,
    val totalPending:   Double = 0.0
)

class DashboardViewModel(private val repo: InvoiceRepository) : ViewModel() {

    val invoices = repo.observeInvoices()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val company = repo.observeCompany()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val stats = invoices.map { list ->
        DashboardStats(
            totalInvoices = list.size,
            totalRevenue  = list.sumOf { it.grandTotal },
            totalPending  = list.filter { it.status != "PAID" }.sumOf { it.balanceDue }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DashboardStats())

    val recentInvoices = invoices.map { it.take(5) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _pdfPath = MutableStateFlow<String?>(null)
    val pdfPath: StateFlow<String?> = _pdfPath

    fun generateAndShare(context: Context, invoice: Invoice) = viewModelScope.launch {
        val items = repo.getInvoiceItems(invoice.id)
        val co    = repo.getCompany()
        val path  = PdfGenerator.generate(context, co, invoice, items)
        if (path != null) repo.updatePdfPath(invoice.id, path)
        _pdfPath.value = path
    }

    fun clearPdfPath() { _pdfPath.value = null }
    fun deleteInvoice(invoice: Invoice) = viewModelScope.launch { repo.deleteInvoice(invoice) }
}

class DashboardViewModelFactory(private val repo: InvoiceRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(repo) as T
}

// ─────────────────────────────────────────────────────────────────────────────
// SETTINGS VIEW MODEL
// ─────────────────────────────────────────────────────────────────────────────

class SettingsViewModel(private val repo: InvoiceRepository) : ViewModel() {
    val company = repo.observeCompany()
        .stateIn(viewModelScope, SharingStarted.Eagerly, CompanyProfile())
    fun save(profile: CompanyProfile) = viewModelScope.launch { repo.saveCompany(profile) }
}

class SettingsViewModelFactory(private val repo: InvoiceRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = SettingsViewModel(repo) as T
}

// ─────────────────────────────────────────────────────────────────────────────
// HISTORY VIEW MODEL
// ─────────────────────────────────────────────────────────────────────────────

class HistoryViewModel(private val repo: InvoiceRepository) : ViewModel() {
    val allInvoices = repo.observeInvoices()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _pdfPath = MutableStateFlow<String?>(null)
    val pdfPath: StateFlow<String?> = _pdfPath

    fun deleteInvoice(invoice: Invoice) = viewModelScope.launch { repo.deleteInvoice(invoice) }

    fun generatePdf(context: Context, invoice: Invoice) = viewModelScope.launch {
        val items = repo.getInvoiceItems(invoice.id)
        val co    = repo.getCompany()
        val path  = PdfGenerator.generate(context, co, invoice, items)
        if (path != null) repo.updatePdfPath(invoice.id, path)
        _pdfPath.value = path
    }

    fun clearPdf() { _pdfPath.value = null }
}

class HistoryViewModelFactory(private val repo: InvoiceRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = HistoryViewModel(repo) as T
}
