package com.phoenix.invoice.pdf

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.phoenix.invoice.data.db.entities.CompanyProfile
import com.phoenix.invoice.data.db.entities.Invoice
import com.phoenix.invoice.data.db.entities.InvoiceItem
import com.phoenix.invoice.utils.toDisplayDateLong
import com.phoenix.invoice.utils.toRupee
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    // A4 @ 72 dpi
    private const val W = 595f
    private const val H = 842f
    private const val M = 36f

    fun generate(
        context: Context,
        company: CompanyProfile,
        invoice: Invoice,
        items: List<InvoiceItem>
    ): String? {
        return try {
            val doc  = PdfDocument()
            val info = PdfDocument.PageInfo.Builder(W.toInt(), H.toInt(), 1).create()
            val page = doc.startPage(info)
            val c    = page.canvas

            when (invoice.template) {
                1    -> renderGSTProfessional(c, company, invoice, items, context)
                2    -> renderElegantCorporate(c, company, invoice, items, context)
                3    -> renderCompactRetail(c, company, invoice, items, context)
                4    -> renderCreativeBold(c, company, invoice, items, context)
                else -> renderMinimalModern(c, company, invoice, items, context)
            }

            doc.finishPage(page)
            val dir  = File(context.getExternalFilesDir(null), "PhoenixInvoices")
            dir.mkdirs()
            val file = File(dir, "Invoice-${invoice.invoiceNumber}.pdf")
            doc.writeTo(FileOutputStream(file))
            doc.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ── TEMPLATE 0: MINIMAL MODERN ───────────────────────────────────────

    private fun renderMinimalModern(c: Canvas, co: CompanyProfile, inv: Invoice, items: List<InvoiceItem>, ctx: Context) {
        c.drawRect(0f, 0f, W, 130f, fill(0xFF16213EL))
        c.drawRect(0f, 130f, W, 135f, fill(0xFFE94560L))

        var headerTextX = M
        loadLogo(ctx, co.logoUri, 80, 80)?.let {
            c.drawBitmap(it, M, 24f, smooth())
            headerTextX = M + 90f
        }

        c.drawText(co.name.ifEmpty { "Your Company" }, headerTextX, 48f, t(0xFFFFFFFFL, 18f, bold = true))
        c.drawText(co.address, headerTextX, 63f, t(0xFFB0BEC5L, 8f))
        if (co.phone.isNotEmpty()) c.drawText("Ph: ${co.phone}   Email: ${co.email}", headerTextX, 75f, t(0xFFB0BEC5L, 8f))
        if (co.gstin.isNotEmpty()) c.drawText("GSTIN: ${co.gstin}", headerTextX, 87f, t(0xFFFFB74DL, 8f, bold = true))

        c.drawText("INVOICE", W - M, 52f, t(0xFFE94560L, 28f, bold = true, align = Paint.Align.RIGHT))
        c.drawText("#${inv.invoiceNumber}", W - M, 70f, t(0xFFFFFFFFL, 11f, align = Paint.Align.RIGHT))
        c.drawText(inv.invoiceDate.toDisplayDateLong(), W - M, 83f, t(0xFF90A4AEL, 8f, align = Paint.Align.RIGHT))
        inv.dueDate?.let { c.drawText("Due: ${it.toDisplayDateLong()}", W - M, 96f, t(0xFF90A4AEL, 8f, align = Paint.Align.RIGHT)) }

        var y = 152f
        c.drawText("BILL TO", M, y, t(0xFFE94560L, 8f, bold = true))
        y += 14f
        c.drawText(inv.customerName, M, y, t(0xFF1A1A2EL, 14f, bold = true))
        y += 14f
        if (inv.customerAddress.isNotEmpty()) { c.drawText(inv.customerAddress, M, y, t(0xFF546E7AL, 8f)); y += 12f }
        if (inv.customerPhone.isNotEmpty())   { c.drawText("Ph: ${inv.customerPhone}", M, y, t(0xFF546E7AL, 8f)); y += 12f }
        if (inv.customerGstin.isNotEmpty())   { c.drawText("GSTIN: ${inv.customerGstin}", M, y, t(0xFF546E7AL, 8f)); y += 12f }
        y += 6f
        c.drawLine(M, y, W - M, y, stroke(0xFFE0E0E0L, 0.8f))
        y += 14f

        y = drawTable(c, items, y)
        drawTotals(c, inv, y, accentColor = 0xFFE94560L)
        drawFooter(c, co.name, 0xFF16213EL)
    }

    // ── TEMPLATE 1: GST PROFESSIONAL ─────────────────────────────────────

    private fun renderGSTProfessional(c: Canvas, co: CompanyProfile, inv: Invoice, items: List<InvoiceItem>, ctx: Context) {
        c.drawRect(0f, 0f, W, 6f, fill(0xFFE65100L))
        c.drawRect(0f, 6f, W, H, fill(0xFFFAFAFAL))

        var y = 18f
        c.drawText("TAX INVOICE", W / 2f, y + 16f, t(0xFFE65100L, 20f, bold = true, align = Paint.Align.CENTER))
        y += 36f

        loadLogo(ctx, co.logoUri, 56, 56)?.let { c.drawBitmap(it, M, y, smooth()) }
        val lx = if (co.logoUri.isNotEmpty()) M + 64f else M
        c.drawText(co.name.ifEmpty { "Your Company" }, lx, y + 14f, t(0xFF212121L, 14f, bold = true))
        var ly = y + 28f
        if (co.address.isNotEmpty()) { c.drawText(co.address, lx, ly, t(0xFF616161L, 8f)); ly += 12f }
        if (co.phone.isNotEmpty())   { c.drawText("Ph: ${co.phone}", lx, ly, t(0xFF616161L, 8f)); ly += 12f }
        if (co.email.isNotEmpty())   { c.drawText(co.email, lx, ly, t(0xFF616161L, 8f)); ly += 12f }
        if (co.gstin.isNotEmpty())   { c.drawText("GSTIN: ${co.gstin}", lx, ly, t(0xFF212121L, 9f, bold = true)) }

        fun metaRow(label: String, value: String, ry: Float) {
            c.drawText(label, W - M - 85f, ry, t(0xFF757575L, 9f))
            c.drawText(value, W - M, ry, t(0xFF212121L, 10f, bold = true, align = Paint.Align.RIGHT))
        }
        metaRow("Invoice No:", inv.invoiceNumber, y + 14f)
        metaRow("Date:", inv.invoiceDate.toDisplayDateLong(), y + 28f)
        inv.dueDate?.let { metaRow("Due Date:", it.toDisplayDateLong(), y + 42f) }

        y = 126f
        c.drawLine(M, y, W - M, y, stroke(0xFFE65100L, 1.5f)); y += 12f

        val bx = RectF(M, y, W / 2f - 8f, y + 66f)
        c.drawRoundRect(bx, 6f, 6f, fill(0xFFFFF3E0L))
        c.drawRoundRect(bx, 6f, 6f, stroke(0xFFFFCC80L, 1f))
        c.drawText("BILL TO", M + 10f, y + 14f, t(0xFFE65100L, 8f, bold = true))
        c.drawText(inv.customerName, M + 10f, y + 28f, t(0xFF212121L, 12f, bold = true))
        if (inv.customerAddress.isNotEmpty()) c.drawText(inv.customerAddress, M + 10f, y + 42f, t(0xFF616161L, 8f))
        if (inv.customerPhone.isNotEmpty())   c.drawText("Ph: ${inv.customerPhone}", M + 10f, y + 54f, t(0xFF616161L, 8f))
        if (inv.customerGstin.isNotEmpty())
            c.drawText("GSTIN: ${inv.customerGstin}", W / 2f + 10f, y + 28f, t(0xFF616161L, 8f))

        y += 76f
        c.drawLine(M, y, W - M, y, stroke(0xFFE65100L, 1.5f)); y += 14f
        y = drawTable(c, items, y, headerColor = 0xFFBF360CL)
        drawTotals(c, inv, y, accentColor = 0xFFE65100L)
        drawFooter(c, co.name, 0xFFE65100L)
    }

    // ── TEMPLATE 2: ELEGANT CORPORATE ────────────────────────────────────

    private fun renderElegantCorporate(c: Canvas, co: CompanyProfile, inv: Invoice, items: List<InvoiceItem>, ctx: Context) {
        c.drawRect(0f, 0f, W, 110f, fill(0xFF004D40L))
        c.drawRect(0f, 110f, W, 116f, fill(0xFF00BFA5L))

        loadLogo(ctx, co.logoUri, 72, 72)?.let { c.drawBitmap(it, M, 18f, smooth()) }
        val tx = if (co.logoUri.isNotEmpty()) M + 82f else M
        c.drawText(co.name.ifEmpty { "Your Company" }, tx, 42f, t(0xFFFFFFFFL, 17f, bold = true))
        c.drawText(co.address, tx, 56f, t(0xFF80CBC4L, 8f))
        if (co.phone.isNotEmpty()) c.drawText("${co.phone}  |  ${co.email}", tx, 68f, t(0xFF80CBC4L, 8f))
        if (co.gstin.isNotEmpty()) c.drawText("GSTIN: ${co.gstin}", tx, 80f, t(0xFF80CBC4L, 8f))

        c.drawText("INVOICE", W - M, 46f, t(0xFF80CBC4L, 10f, bold = true, align = Paint.Align.RIGHT))
        c.drawText(inv.invoiceNumber, W - M, 64f, t(0xFFFFFFFFL, 16f, bold = true, align = Paint.Align.RIGHT))
        c.drawText(inv.invoiceDate.toDisplayDateLong(), W - M, 78f, t(0xFF80CBC4L, 8f, align = Paint.Align.RIGHT))

        var y = 134f
        c.drawText("BILLED TO", M, y, t(0xFF00695CL, 8f, bold = true))
        y += 14f
        c.drawText(inv.customerName, M, y, t(0xFF1A1A2EL, 14f, bold = true))
        y += 14f
        if (inv.customerAddress.isNotEmpty()) { c.drawText(inv.customerAddress, M, y, t(0xFF546E7AL, 8f)); y += 12f }
        if (inv.customerPhone.isNotEmpty())   { c.drawText("Ph: ${inv.customerPhone}", M, y, t(0xFF546E7AL, 8f)); y += 12f }
        y += 6f
        c.drawLine(M, y, W - M, y, stroke(0xFF80CBC4L, 1f)); y += 14f
        y = drawTable(c, items, y, headerColor = 0xFF004D40L)
        drawTotals(c, inv, y, accentColor = 0xFF00695CL)
        drawFooter(c, co.name, 0xFF004D40L)
    }

    // ── TEMPLATE 3: COMPACT RETAIL ───────────────────────────────────────

    private fun renderCompactRetail(c: Canvas, co: CompanyProfile, inv: Invoice, items: List<InvoiceItem>, ctx: Context) {
        var y = M
        loadLogo(ctx, co.logoUri, 56, 56)?.let {
            c.drawBitmap(it, (W - 56f) / 2f, y, smooth()); y += 62f
        }

        c.drawText(co.name.ifEmpty { "Your Shop" }, W / 2f, y + 18f, t(0xFF2E7D32L, 22f, bold = true, align = Paint.Align.CENTER))
        y += 30f
        c.drawText("${co.address}  |  ${co.phone}", W / 2f, y, t(0xFF555555L, 8f, align = Paint.Align.CENTER))
        if (co.gstin.isNotEmpty()) { y += 12f; c.drawText("GSTIN: ${co.gstin}", W / 2f, y, t(0xFF555555L, 8f, align = Paint.Align.CENTER)) }
        y += 8f
        c.drawLine(M, y, W - M, y, stroke(0xFF2E7D32L, 2f))
        y += 4f
        c.drawLine(M, y, W - M, y, stroke(0xFFA5D6A7L, 0.5f))
        y += 12f

        c.drawText("Invoice: ${inv.invoiceNumber}", M, y, t(0xFF333333L, 9f, bold = true))
        c.drawText(inv.invoiceDate.toDisplayDateLong(), W - M, y, t(0xFF333333L, 9f, align = Paint.Align.RIGHT))
        y += 13f
        c.drawText("Customer: ${inv.customerName}  ${inv.customerPhone}", M, y, t(0xFF111111L, 9f))
        y += 16f
        c.drawLine(M, y, W - M, y, stroke(0xFFA5D6A7L, 0.5f)); y += 12f

        y = drawTable(c, items, y, headerColor = 0xFF1B5E20L, rowHeight = 18f)
        drawTotals(c, inv, y, accentColor = 0xFF2E7D32L)
        drawFooter(c, co.name, 0xFF2E7D32L)
    }

    // ── TEMPLATE 4: CREATIVE BOLD ─────────────────────────────────────────

    private fun renderCreativeBold(c: Canvas, co: CompanyProfile, inv: Invoice, items: List<InvoiceItem>, ctx: Context) {
        val gradPaint = Paint().apply {
            shader = LinearGradient(0f, 0f, W, 140f,
                intArrayOf(0xFF4A148CL.toInt(), 0xFF311B92L.toInt(), 0xFF1A237EL.toInt()),
                null, Shader.TileMode.CLAMP)
            style = Paint.Style.FILL
        }
        c.drawRect(0f, 0f, W, 140f, gradPaint)
        c.drawRect(0f, 140f, W, 146f, fill(0xFFAA00FFL))

        loadLogo(ctx, co.logoUri, 72, 72)?.let { c.drawBitmap(it, M, 20f, smooth()) }
        val tx = if (co.logoUri.isNotEmpty()) M + 82f else M
        c.drawText(co.name.ifEmpty { "Your Business" }, tx, 44f, t(0xFFFFFFFFL, 18f, bold = true))
        c.drawText(co.address, tx, 58f, t(0xFFCE93D8L, 8f))
        if (co.phone.isNotEmpty()) c.drawText("${co.phone}  |  ${co.email}", tx, 70f, t(0xFFCE93D8L, 8f))
        if (co.gstin.isNotEmpty()) c.drawText("GSTIN: ${co.gstin}", tx, 82f, t(0xFFE1BEE7L, 8f, bold = true))

        c.drawText("INVOICE", W - M, 48f, t(0xFFCE93D8L, 10f, bold = true, align = Paint.Align.RIGHT))
        c.drawText(inv.invoiceNumber, W - M, 68f, t(0xFFFFFFFFL, 16f, bold = true, align = Paint.Align.RIGHT))
        c.drawText(inv.invoiceDate.toDisplayDateLong(), W - M, 82f, t(0xFFCE93D8L, 8f, align = Paint.Align.RIGHT))
        inv.dueDate?.let { c.drawText("Due: ${it.toDisplayDateLong()}", W - M, 94f, t(0xFFCE93D8L, 8f, align = Paint.Align.RIGHT)) }

        var y = 164f
        c.drawText("BILL TO", M, y, t(0xFF7B1FA2L, 8f, bold = true))
        y += 14f
        c.drawText(inv.customerName, M, y, t(0xFF1A1A2EL, 14f, bold = true))
        y += 14f
        if (inv.customerAddress.isNotEmpty()) { c.drawText(inv.customerAddress, M, y, t(0xFF546E7AL, 8f)); y += 12f }
        if (inv.customerPhone.isNotEmpty())   { c.drawText("Ph: ${inv.customerPhone}", M, y, t(0xFF546E7AL, 8f)); y += 12f }
        y += 6f
        c.drawLine(M, y, W - M, y, stroke(0xFFE1BEE7L, 1f)); y += 14f
        y = drawTable(c, items, y, headerColor = 0xFF4A148CL)
        drawTotals(c, inv, y, accentColor = 0xFF7B1FA2L)
        drawFooter(c, co.name, 0xFF4A148CL)
    }

    // ── SHARED: ITEMS TABLE ───────────────────────────────────────────────

    private fun drawTable(
        c: Canvas,
        items: List<InvoiceItem>,
        startY: Float,
        headerColor: Long = 0xFF263238L,
        rowHeight: Float  = 20f
    ): Float {
        var y = startY
        c.drawRect(M, y, W - M, y + 24f, fill(headerColor))

        val hT  = t(0xFFFFFFFFL, 8f, bold = true)
        val hTR = t(0xFFFFFFFFL, 8f, bold = true, align = Paint.Align.RIGHT)
        val cols = cols()
        c.drawText("#",      cols[0], y + 16f, hT)
        c.drawText("ITEM",   cols[1], y + 16f, hT)
        c.drawText("QTY",    cols[2], y + 16f, hTR)
        c.drawText("RATE",   cols[3], y + 16f, hTR)
        c.drawText("TAX%",   cols[4], y + 16f, hTR)
        c.drawText("AMOUNT", W - M,   y + 16f, hTR)
        y += 24f

        items.filter { it.isValid }.forEachIndexed { i, item ->
            // Use explicit Long literals for row background colors
            val rowBg = if (i % 2 == 0) 0xFFFFFFFFL else 0xFFF8F9FAL
            c.drawRect(M, y, W - M, y + rowHeight, fill(rowBg))
            c.drawLine(M, y + rowHeight, W - M, y + rowHeight, stroke(0xFFEEEEEEL, 0.5f))

            val rT  = t(0xFF212121L, 9f)
            val rTR = t(0xFF212121L, 9f, align = Paint.Align.RIGHT)
            val name = if (item.name.length > 30) item.name.take(27) + "…" else item.name
            c.drawText("${i + 1}",                      cols[0], y + rowHeight - 6f, rT)
            c.drawText(name,                            cols[1], y + rowHeight - 6f, rT)
            c.drawText(fmtN(item.quantity),             cols[2], y + rowHeight - 6f, rTR)
            c.drawText(item.unitPrice.toRupee(),        cols[3], y + rowHeight - 6f, rTR)
            c.drawText("${fmtN(item.taxPct)}%",         cols[4], y + rowHeight - 6f, rTR)
            c.drawText(item.lineTotal.toRupee(),        W - M,   y + rowHeight - 6f, rTR)
            y += rowHeight
        }
        c.drawLine(M, y, W - M, y, stroke(0xFF263238L, 1f))
        return y + 12f
    }

    // ── SHARED: TOTALS ────────────────────────────────────────────────────

    private fun drawTotals(c: Canvas, inv: Invoice, startY: Float, accentColor: Long) {
        var y  = startY
        val lx = W - M - 175f
        val vx = W - M

        fun row(label: String, value: String, col: Long = 0xFF546E7AL, sz: Float = 9f, bold: Boolean = false) {
            c.drawText(label, lx, y, t(col, sz, bold))
            c.drawText(value, vx, y, t(col, sz, bold, align = Paint.Align.RIGHT))
            y += sz + 7f
        }

        row("Subtotal:", inv.subtotal.toRupee())
        if (inv.totalDiscount > 0) row("Discount:", "− ${inv.totalDiscount.toRupee()}", 0xFF2E7D32L)
        if (inv.totalTax > 0)      row("GST / Tax:", inv.totalTax.toRupee())
        y += 2f
        c.drawLine(lx - 4f, y, vx + 4f, y, stroke(0xFFE0E0E0L, 0.5f)); y += 6f

        c.drawRect(lx - 8f, y - 4f, vx + 4f, y + 20f, fill(accentColor))
        c.drawText("GRAND TOTAL:", lx, y + 13f, t(0xFFFFFFFFL, 11f, bold = true))
        c.drawText(inv.grandTotal.toRupee(), vx, y + 13f,
            t(0xFFFFFFFFL, 13f, bold = true, align = Paint.Align.RIGHT))
        y += 28f

        if (inv.amountPaid > 0) {
            row("Amount Paid:", inv.amountPaid.toRupee())
            val balCol = if (inv.balanceDue > 0) 0xFFC62828L else 0xFF2E7D32L
            val balLbl = if (inv.balanceDue > 0) "Balance Due:" else "✓ Paid in Full"
            row(balLbl, inv.balanceDue.toRupee(), balCol, sz = 11f, bold = true)
        }

        if (inv.notes.isNotBlank()) {
            y += 12f
            c.drawLine(M, y, W - M, y, stroke(0xFFE0E0E0L, 0.5f)); y += 12f
            c.drawText("NOTES:", M, y, t(0xFF546E7AL, 8f, bold = true)); y += 12f
            val notes = if (inv.notes.length > 130) inv.notes.take(127) + "…" else inv.notes
            c.drawText(notes, M, y, t(0xFF757575L, 8f))
        }
    }

    private fun drawFooter(c: Canvas, companyName: String, color: Long) {
        val y = H - 30f
        c.drawLine(M, y - 10f, W - M, y - 10f, stroke(0xFFE0E0E0L, 0.5f))
        c.drawText(
            "Thank you for your business! — $companyName  |  Phoenix Invoice",
            W / 2f, y, t(0xFF9E9E9EL, 7f, align = Paint.Align.CENTER)
        )
    }

    // ── HELPERS ───────────────────────────────────────────────────────────

    // FIX: Only Long overload. Kotlin widens Int literals that overflow Int → Long automatically.
    private fun t(
        color: Long, size: Float, bold: Boolean = false, align: Paint.Align = Paint.Align.LEFT
    ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toInt()
        textSize   = size
        typeface   = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        textAlign  = align
    }

    private fun fill(color: Long) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toInt()
        style      = Paint.Style.FILL
    }

    private fun stroke(color: Long, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color  = color.toInt()
        strokeWidth = width
        style       = Paint.Style.STROKE
    }

    private fun smooth() = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private fun cols() = arrayOf(M, M + 20f, M + 240f, M + 294f, M + 352f)

    private fun fmtN(d: Double): String =
        if (d == d.toLong().toDouble()) d.toLong().toString() else "%.2f".format(d)

    private fun loadLogo(ctx: Context, uri: String, maxW: Int, maxH: Int): Bitmap? {
        if (uri.isEmpty()) return null
        return try {
            ctx.contentResolver.openInputStream(android.net.Uri.parse(uri))?.use { stream ->
                val raw   = BitmapFactory.decodeStream(stream) ?: return null
                val scale = minOf(maxW.toFloat() / raw.width, maxH.toFloat() / raw.height, 1f)
                if (scale < 1f)
                    Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
                else raw
            }
        } catch (_: Exception) { null }
    }
}
