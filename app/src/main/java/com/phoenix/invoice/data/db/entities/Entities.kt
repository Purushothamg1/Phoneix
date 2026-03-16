package com.phoenix.invoice.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// ─────────────────────────────────────────────────────────────────────────────
// COMPANY PROFILE  (singleton — always id = 1)
// ─────────────────────────────────────────────────────────────────────────────

@Entity(tableName = "company_profile")
@Parcelize
data class CompanyProfile(
    @PrimaryKey val id: Int = 1,
    val name: String        = "",
    val address: String     = "",
    val phone: String       = "",
    val email: String       = "",
    val gstin: String       = "",
    val logoUri: String     = "",
    val defaultTax: Double  = 18.0,
    val invoicePrefix: String = "PHX",
    val bankDetails: String = "",
    val upiId: String       = ""
) : Parcelable

// ─────────────────────────────────────────────────────────────────────────────
// CUSTOMER
// ─────────────────────────────────────────────────────────────────────────────

@Entity(tableName = "customers", indices = [Index("name")])
@Parcelize
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String        = "",
    val phone: String       = "",
    val email: String       = "",
    val address: String     = "",
    val gstin: String       = "",
    val createdAt: Long     = System.currentTimeMillis()
) : Parcelable

// ─────────────────────────────────────────────────────────────────────────────
// INVOICE
// ─────────────────────────────────────────────────────────────────────────────

@Entity(
    tableName  = "invoices",
    foreignKeys = [ForeignKey(
        entity        = Customer::class,
        parentColumns = ["id"],
        childColumns  = ["customerId"],
        onDelete      = ForeignKey.SET_NULL
    )],
    indices = [Index("customerId"), Index("invoiceNumber")]
)
@Parcelize
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String   = "",
    val customerId: Long?       = null,
    val customerName: String    = "",
    val customerPhone: String   = "",
    val customerAddress: String = "",
    val customerGstin: String   = "",
    val invoiceDate: Long       = System.currentTimeMillis(),
    val dueDate: Long?          = null,
    val notes: String           = "",
    val template: Int           = 0,          // 0..4
    val subtotal: Double        = 0.0,
    val totalDiscount: Double   = 0.0,
    val totalTax: Double        = 0.0,
    val grandTotal: Double      = 0.0,
    val amountPaid: Double      = 0.0,
    val status: String          = "UNPAID",   // UNPAID | PAID | PARTIAL
    val pdfPath: String         = "",
    val createdAt: Long         = System.currentTimeMillis()
) : Parcelable {
    val balanceDue: Double get() = (grandTotal - amountPaid).coerceAtLeast(0.0)
}

// ─────────────────────────────────────────────────────────────────────────────
// INVOICE ITEM
// ─────────────────────────────────────────────────────────────────────────────

@Entity(
    tableName   = "invoice_items",
    foreignKeys = [ForeignKey(
        entity        = Invoice::class,
        parentColumns = ["id"],
        childColumns  = ["invoiceId"],
        onDelete      = ForeignKey.CASCADE
    )],
    indices = [Index("invoiceId")]
)
@Parcelize
data class InvoiceItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long      = 0,
    val name: String         = "",
    val quantity: Double     = 1.0,
    val unitPrice: Double    = 0.0,
    val discountPct: Double  = 0.0,
    val taxPct: Double       = 18.0,
    val sortOrder: Int       = 0
) : Parcelable {
    val subtotal: Double        get() = quantity * unitPrice
    val discountAmount: Double  get() = subtotal * discountPct / 100.0
    val taxableAmount: Double   get() = subtotal - discountAmount
    val taxAmount: Double       get() = taxableAmount * taxPct / 100.0
    val lineTotal: Double       get() = taxableAmount + taxAmount
    val isValid: Boolean        get() = name.isNotBlank() && unitPrice > 0.0
}
