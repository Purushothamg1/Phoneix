package com.phoenix.invoice.utils

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// ── Currency ──────────────────────────────────────────────────────────────────

private val rupeeFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

fun formatRupee(amount: Double): String = rupeeFormat.format(amount)

fun Double.toRupee(): String = rupeeFormat.format(this)

// ── Date ──────────────────────────────────────────────────────────────────────

private val displaySdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
private val displayLong = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

fun Long.toDisplayDate(): String    = displaySdf.format(Date(this))
fun Long.toDisplayDateLong(): String = displayLong.format(Date(this))
fun String.toEpoch(): Long? = try { displaySdf.parse(this)?.time } catch (_: Exception) { null }

fun showDatePicker(context: Context, current: String, onPick: (String) -> Unit) {
    val cal = Calendar.getInstance()
    try { displaySdf.parse(current)?.let { cal.time = it } } catch (_: Exception) {}
    DatePickerDialog(context, { _, y, m, d ->
        onPick(String.format(Locale.US, "%02d/%02d/%04d", d, m + 1, y))
    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
}

// ── WhatsApp ──────────────────────────────────────────────────────────────────

fun openWhatsApp(
    context: Context,
    phone: String,
    customerName: String,
    invoiceNumber: String,
    total: Double,
    pdfPath: String?,
    companyName: String
) {
    val message = buildString {
        append("Hello $customerName,\n\n")
        append("Please find your invoice attached.\n\n")
        append("Invoice Number: $invoiceNumber\n")
        append("Amount: ${total.toRupee()}\n\n")
        append("Thank you for your business!\n")
        append("— $companyName")
    }

    // Try to send PDF directly via WhatsApp
    if (pdfPath != null) {
        val file = File(pdfPath)
        if (file.exists()) {
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", file
            )
            val waIntent = Intent(Intent.ACTION_SEND).apply {
                type    = "application/pdf"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try { context.startActivity(waIntent); return } catch (_: Exception) {}

            // WhatsApp Business fallback
            val waBiz = Intent(Intent.ACTION_SEND).apply {
                type    = "application/pdf"
                setPackage("com.whatsapp.w4b")
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try { context.startActivity(waBiz); return } catch (_: Exception) {}
        }
    }

    // Fallback: wa.me link
    val cleanPhone = phone.replace(Regex("[^0-9+]"), "")
    val url = if (cleanPhone.isNotEmpty()) {
        "https://wa.me/$cleanPhone?text=${URLEncoder.encode(message, "UTF-8")}"
    } else {
        "https://wa.me/?text=${URLEncoder.encode(message, "UTF-8")}"
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {}
}

// ── Share PDF ─────────────────────────────────────────────────────────────────

fun sharePdf(context: Context, pdfPath: String) {
    val file = File(pdfPath)
    if (!file.exists()) return
    val uri = FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", file
    )
    context.startActivity(Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply {
            type    = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        },
        "Share Invoice"
    ))
}

fun openPdf(context: Context, pdfPath: String) {
    val file = File(pdfPath)
    if (!file.exists()) return
    val uri = FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", file
    )
    try {
        context.startActivity(Intent.createChooser(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            "Open PDF"
        ))
    } catch (_: Exception) {}
}
