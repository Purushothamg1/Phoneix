package com.phoenix.invoice.data.repository

import com.phoenix.invoice.data.db.AppDatabase
import com.phoenix.invoice.data.db.entities.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class InvoiceRepository(db: AppDatabase) {

    private val companyDao     = db.companyProfileDao()
    private val customerDao    = db.customerDao()
    private val invoiceDao     = db.invoiceDao()
    private val invoiceItemDao = db.invoiceItemDao()

    // ── Company ───────────────────────────────────────────────────────────

    fun observeCompany(): Flow<CompanyProfile?> = companyDao.observe()
    suspend fun getCompany(): CompanyProfile    = companyDao.get() ?: CompanyProfile()
    suspend fun saveCompany(p: CompanyProfile)  = companyDao.upsert(p)

    // ── Customers ─────────────────────────────────────────────────────────

    fun observeCustomers(): Flow<List<Customer>> = customerDao.observeAll()
    suspend fun searchCustomers(q: String)       = customerDao.search(q)
    suspend fun recentCustomers()                = customerDao.recent()
    suspend fun saveCustomer(c: Customer)        = customerDao.upsert(c)
    suspend fun deleteCustomer(c: Customer)      = customerDao.delete(c)

    // ── Invoices ──────────────────────────────────────────────────────────

    fun observeInvoices(): Flow<List<Invoice>>   = invoiceDao.observeAll()
    suspend fun getInvoice(id: Long)             = invoiceDao.getById(id)
    suspend fun getInvoiceItems(id: Long)        = invoiceItemDao.getForInvoice(id)
    suspend fun deleteInvoice(inv: Invoice)      = invoiceDao.delete(inv)
    suspend fun updatePdfPath(id: Long, path: String) = invoiceDao.updatePdfPath(id, path)

    suspend fun invoiceCount()  = invoiceDao.count()
    suspend fun totalRevenue()  = invoiceDao.totalRevenue()
    suspend fun totalPending()  = invoiceDao.totalPending()
    suspend fun customerCount() = customerDao.count()

    // ── Auto-increment invoice number ─────────────────────────────────────

    suspend fun nextInvoiceNumber(prefix: String): String {
        val count  = invoiceDao.totalCount()
        val seq    = String.format(Locale.US, "%04d", count + 1)
        val year   = SimpleDateFormat("yy", Locale.US).format(Date())
        val month  = SimpleDateFormat("MM", Locale.US).format(Date())
        return "$prefix-$year$month-$seq"
    }

    // ── Save full invoice with items (atomic) ─────────────────────────────

    suspend fun saveInvoice(invoice: Invoice, items: List<InvoiceItem>): Long {
        val grand = items.sumOf { it.lineTotal }
        val paid  = invoice.amountPaid
        val status = when {
            paid <= 0.0    -> "UNPAID"
            paid >= grand  -> "PAID"
            else           -> "PARTIAL"
        }
        val computed = invoice.copy(
            subtotal      = items.sumOf { it.subtotal },
            totalDiscount = items.sumOf { it.discountAmount },
            totalTax      = items.sumOf { it.taxAmount },
            grandTotal    = grand,
            status        = status
        )
        val invoiceId = if (computed.id == 0L) {
            invoiceDao.insert(computed)
        } else {
            invoiceItemDao.deleteForInvoice(computed.id)
            invoiceDao.update(computed)
            computed.id
        }
        val withId = items.mapIndexed { i, item ->
            item.copy(invoiceId = invoiceId, sortOrder = i)
        }
        invoiceItemDao.insertAll(withId)
        return invoiceId
    }

    // ── Item autocomplete ─────────────────────────────────────────────────

    suspend fun suggestItemNames(q: String) = invoiceItemDao.suggestNames(q)
}
