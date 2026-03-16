package com.phoenix.invoice.data.db.dao

import androidx.room.*
import com.phoenix.invoice.data.db.entities.*
import kotlinx.coroutines.flow.Flow

// ─────────────────────────────────────────────────────────────────────────────
// COMPANY PROFILE DAO
// ─────────────────────────────────────────────────────────────────────────────

@Dao
interface CompanyProfileDao {
    @Query("SELECT * FROM company_profile WHERE id = 1 LIMIT 1")
    fun observe(): Flow<CompanyProfile?>

    @Query("SELECT * FROM company_profile WHERE id = 1 LIMIT 1")
    suspend fun get(): CompanyProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: CompanyProfile)
}

// ─────────────────────────────────────────────────────────────────────────────
// CUSTOMER DAO
// ─────────────────────────────────────────────────────────────────────────────

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun observeAll(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%' ORDER BY name LIMIT 10")
    suspend fun search(query: String): List<Customer>

    @Query("SELECT * FROM customers ORDER BY createdAt DESC LIMIT 5")
    suspend fun recent(): List<Customer>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(customer: Customer): Long

    @Delete
    suspend fun delete(customer: Customer)

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun count(): Int
}

// ─────────────────────────────────────────────────────────────────────────────
// INVOICE DAO
// ─────────────────────────────────────────────────────────────────────────────

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Invoice?

    @Query("SELECT * FROM invoices WHERE status = :status ORDER BY createdAt DESC")
    fun observeByStatus(status: String): Flow<List<Invoice>>

    @Query("SELECT COUNT(*) FROM invoices")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM invoices")
    suspend fun totalCount(): Int

    // FIX: balanceDue is NOT a DB column — compute it directly in SQL
    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM invoices")
    suspend fun totalRevenue(): Double

    // FIX: was SELECT SUM(balanceDue) — balanceDue doesn't exist as a column
    @Query("SELECT COALESCE(SUM(grandTotal - amountPaid), 0.0) FROM invoices WHERE status != 'PAID'")
    suspend fun totalPending(): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(invoice: Invoice): Long

    @Update
    suspend fun update(invoice: Invoice)

    @Delete
    suspend fun delete(invoice: Invoice)

    @Query("UPDATE invoices SET pdfPath = :path WHERE id = :id")
    suspend fun updatePdfPath(id: Long, path: String)

    @Query("UPDATE invoices SET status = :status, amountPaid = :paid WHERE id = :id")
    suspend fun updatePayment(id: Long, status: String, paid: Double)
}

// ─────────────────────────────────────────────────────────────────────────────
// INVOICE ITEM DAO
// ─────────────────────────────────────────────────────────────────────────────

@Dao
interface InvoiceItemDao {
    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId ORDER BY sortOrder ASC")
    suspend fun getForInvoice(invoiceId: Long): List<InvoiceItem>

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId ORDER BY sortOrder ASC")
    fun observeForInvoice(invoiceId: Long): Flow<List<InvoiceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InvoiceItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: InvoiceItem): Long

    @Delete
    suspend fun delete(item: InvoiceItem)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteForInvoice(invoiceId: Long)

    @Query("SELECT DISTINCT name FROM invoice_items WHERE name LIKE '%' || :query || '%' ORDER BY name LIMIT 8")
    suspend fun suggestNames(query: String): List<String>
}
