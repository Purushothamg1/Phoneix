package com.phoenix.invoice.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.phoenix.invoice.PhoenixApp
import com.phoenix.invoice.data.db.entities.CompanyProfile
import com.phoenix.invoice.data.db.entities.Customer
import com.phoenix.invoice.data.db.entities.Invoice
import com.phoenix.invoice.ui.components.*
import com.phoenix.invoice.ui.theme.*
import com.phoenix.invoice.ui.viewmodel.*
import com.phoenix.invoice.utils.*
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// INVOICE DETAIL SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun InvoiceDetailScreen(invoiceId: Long, onBack: () -> Unit, onEdit: () -> Unit) {
    val ctx   = LocalContext.current
    val repo  = (ctx.applicationContext as PhoenixApp).repository
    val scope = rememberCoroutineScope()

    var invoice by remember { mutableStateOf<Invoice?>(null) }
    var items   by remember { mutableStateOf(listOf<com.phoenix.invoice.data.db.entities.InvoiceItem>()) }
    var company by remember { mutableStateOf(CompanyProfile()) }
    var pdfBusy by remember { mutableStateOf(false) }

    // FIX: use LaunchedEffect instead of runBlocking — no ANR risk
    LaunchedEffect(invoiceId) {
        invoice = repo.getInvoice(invoiceId)
        items   = repo.getInvoiceItems(invoiceId)
        company = repo.getCompany()
    }

    val inv = invoice ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PhoenixRed)
        }
        return
    }

    Scaffold(
        topBar = {
            PhoenixTopBar(
                title  = inv.invoiceNumber,
                onBack = onBack,
                actions = { IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit") } }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Row(
                    modifier              = Modifier.navigationBarsPadding().padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick  = {
                            pdfBusy = true
                            scope.launch {
                                val path = com.phoenix.invoice.pdf.PdfGenerator
                                    .generate(ctx, company, inv, items)
                                if (path != null) {
                                    repo.updatePdfPath(inv.id, path)
                                    openPdf(ctx, path)
                                }
                                pdfBusy = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        border   = BorderStroke(1.dp, PhoenixNavy)
                    ) {
                        if (pdfBusy) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Outlined.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Download", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Button(
                        onClick  = {
                            pdfBusy = true
                            scope.launch {
                                // Generate PDF then share
                                val path = if (inv.pdfPath.isNotEmpty()) inv.pdfPath
                                    else com.phoenix.invoice.pdf.PdfGenerator
                                        .generate(ctx, company, inv, items)
                                        ?.also { repo.updatePdfPath(inv.id, it) }
                                openWhatsApp(ctx, inv.customerPhone, inv.customerName,
                                    inv.invoiceNumber, inv.grandTotal, path, company.name)
                                pdfBusy = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                    ) {
                        Icon(Icons.Default.Send, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("WhatsApp", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        containerColor = Background
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding() + 16.dp,
                start = 16.dp, end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape     = RoundedCornerShape(16.dp),
                    colors    = CardDefaults.cardColors(containerColor = PhoenixNavy),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column {
                                Text("Invoice", fontSize = 11.sp, color = Color.White.copy(0.6f))
                                Text(inv.invoiceNumber, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(inv.invoiceDate.toDisplayDateLong(), fontSize = 12.sp, color = Color.White.copy(0.7f))
                            }
                            StatusBadge(inv.status)
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Customer", fontSize = 10.sp, color = Color.White.copy(0.5f))
                                Text(inv.customerName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                if (inv.customerPhone.isNotEmpty())
                                    Text(inv.customerPhone, fontSize = 12.sp, color = Color.White.copy(0.7f))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total", fontSize = 10.sp, color = Color.White.copy(0.5f))
                                Text(inv.grandTotal.toRupee(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PhoenixGold)
                                if (inv.balanceDue > 0)
                                    Text("Due: ${inv.balanceDue.toRupee()}", fontSize = 11.sp, color = Color(0xFFEF9A9A))
                            }
                        }
                    }
                }
            }
            item {
                SectionCard(title = "Items", icon = Icons.Outlined.Inventory) {
                    items.forEachIndexed { i, item ->
                        if (i > 0) HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text("${item.quantity} × ${item.unitPrice.toRupee()} · Tax ${item.taxPct}%",
                                    fontSize = 11.sp, color = OnSurfaceVar)
                            }
                            Text(item.lineTotal.toRupee(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
            item {
                SectionCard(title = "Summary", icon = Icons.Outlined.Summarize) {
                    fun SummaryRow(label: String, value: String, bold: Boolean = false, color: Color = OnSurface) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, fontSize = 13.sp, color = OnSurfaceVar,
                                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
                            Text(value, fontSize = 13.sp, color = color,
                                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                    SummaryRow("Subtotal", inv.subtotal.toRupee())
                    if (inv.totalDiscount > 0) Row("Discount", "−${inv.totalDiscount.toRupee()}", color = Success)
                    if (inv.totalTax > 0)      Row("Tax", inv.totalTax.toRupee())
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = DividerColor)
                    SummaryRow("Grand Total", inv.grandTotal.toRupee(), bold = true)
                    if (inv.amountPaid > 0) {
                        SummaryRow("Paid", inv.amountPaid.toRupee(), color = Success)
                        SummaryRow("Balance Due", inv.balanceDue.toRupee(), bold = true,
                            color = if (inv.balanceDue > 0) ErrorRed else Success)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HISTORY SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun HistoryScreen(onBack: () -> Unit, onOpenInvoice: (Long) -> Unit, onNewInvoice: () -> Unit) {
    val ctx      = LocalContext.current
    val repo     = (ctx.applicationContext as PhoenixApp).repository
    val vm: HistoryViewModel = viewModel(factory = HistoryViewModelFactory(repo))
    val invoices by vm.allInvoices.collectAsState()
    var search   by remember { mutableStateOf("") }

    val filtered = remember(invoices, search) {
        if (search.isBlank()) invoices
        else invoices.filter {
            it.customerName.contains(search, true) || it.invoiceNumber.contains(search, true)
        }
    }

    Scaffold(
        topBar = { PhoenixTopBar(title = "Invoice History", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewInvoice, containerColor = PhoenixRed, contentColor = Color.White) {
                Icon(Icons.Default.Add, null)
            }
        },
        containerColor = Background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                modifier    = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Search invoices…") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine  = true,
                colors      = OutlinedTextFieldDefaults.colors(focusedBorderColor = PhoenixRed),
                shape       = RoundedCornerShape(12.dp)
            )
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(Icons.Outlined.Receipt, "No invoices found",
                        if (search.isNotEmpty()) "Try a different search" else "Create your first invoice")
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { inv ->
                        InvoiceListItem(
                            invoiceNumber = inv.invoiceNumber,
                            customerName  = inv.customerName,
                            amount        = inv.grandTotal.toRupee(),
                            date          = inv.invoiceDate.toDisplayDate(),
                            status        = inv.status,
                            onClick       = { onOpenInvoice(inv.id) }
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CUSTOMERS SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun CustomersScreen(onBack: () -> Unit) {
    val ctx       = LocalContext.current
    val repo      = (ctx.applicationContext as PhoenixApp).repository
    val customers by repo.observeCustomers().collectAsState(initial = emptyList())
    val scope     = rememberCoroutineScope()
    var search    by remember { mutableStateOf("") }
    var showAdd   by remember { mutableStateOf(false) }

    val filtered = remember(customers, search) {
        if (search.isBlank()) customers
        else customers.filter { it.name.contains(search, true) || it.phone.contains(search, true) }
    }

    Scaffold(
        topBar = { PhoenixTopBar(title = "Customers", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = PhoenixRed, contentColor = Color.White) {
                Icon(Icons.Default.PersonAdd, null)
            }
        },
        containerColor = Background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                modifier    = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Search customers…") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine  = true,
                colors      = OutlinedTextFieldDefaults.colors(focusedBorderColor = PhoenixRed),
                shape       = RoundedCornerShape(12.dp)
            )
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(Icons.Outlined.People, "No customers yet", "Add your first customer")
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { c ->
                        Card(
                            shape     = RoundedCornerShape(12.dp),
                            colors    = CardDefaults.cardColors(containerColor = Color.White),
                            border    = BorderStroke(1.dp, CardBorder),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            ListItem(
                                headlineContent   = { Text(c.name, fontWeight = FontWeight.SemiBold) },
                                supportingContent = {
                                    Column {
                                        if (c.phone.isNotEmpty()) Text(c.phone, fontSize = 12.sp, color = OnSurfaceVar)
                                        if (c.gstin.isNotEmpty()) Text("GSTIN: ${c.gstin}", fontSize = 11.sp, color = OnSurfaceVar)
                                    }
                                },
                                leadingContent = {
                                    Box(
                                        Modifier.size(42.dp).background(PhoenixRed.copy(0.1f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(c.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                            fontWeight = FontWeight.Bold, color = PhoenixRed, fontSize = 18.sp)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        // FIX: use scope.launch instead of GlobalScope — coroutine tied to composable lifecycle
        AddCustomerSheet(
            onSave    = { c -> scope.launch { repo.saveCustomer(c) }; showAdd = false },
            onDismiss = { showAdd = false }
        )
    }
}

@Composable
fun AddCustomerSheet(onSave: (Customer) -> Unit, onDismiss: () -> Unit) {
    var name    by remember { mutableStateOf("") }
    var phone   by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var gstin   by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Add Customer", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))
            PhoenixField(name, { name = it }, "Name *", leadingIcon = Icons.Outlined.Person)
            Spacer(Modifier.height(8.dp))
            PhoenixField(phone, { phone = it }, "Phone", keyboardType = KeyboardType.Phone, leadingIcon = Icons.Outlined.Phone)
            Spacer(Modifier.height(8.dp))
            PhoenixField(address, { address = it }, "Address", singleLine = false, maxLines = 2)
            Spacer(Modifier.height(8.dp))
            PhoenixField(gstin, { gstin = it }, "GSTIN", capitalization = KeyboardCapitalization.Characters)
            Spacer(Modifier.height(16.dp))
            PhoenixButton(
                text     = "Save Customer",
                onClick  = { if (name.isNotBlank()) onSave(Customer(name = name, phone = phone, address = address, gstin = gstin)) },
                modifier = Modifier.fillMaxWidth(),
                icon     = Icons.Default.Check
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SETTINGS SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx  = LocalContext.current
    val repo = (ctx.applicationContext as PhoenixApp).repository
    val vm: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(repo))
    val saved by vm.company.collectAsState()

    var name    by remember(saved.name)    { mutableStateOf(saved.name) }
    var address by remember(saved.address) { mutableStateOf(saved.address) }
    var phone   by remember(saved.phone)   { mutableStateOf(saved.phone) }
    var email   by remember(saved.email)   { mutableStateOf(saved.email) }
    var gstin   by remember(saved.gstin)   { mutableStateOf(saved.gstin) }
    var prefix  by remember(saved.invoicePrefix) { mutableStateOf(saved.invoicePrefix.ifEmpty { "PHX" }) }
    var tax     by remember(saved.defaultTax.toString()) { mutableStateOf(if (saved.defaultTax > 0) saved.defaultTax.toString() else "18") }
    var bank    by remember(saved.bankDetails) { mutableStateOf(saved.bankDetails) }
    var upi     by remember(saved.upiId)       { mutableStateOf(saved.upiId) }
    var logoUri by remember(saved.logoUri)     { mutableStateOf(saved.logoUri) }
    var showSaved by remember { mutableStateOf(false) }

    val logoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            try { ctx.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) {}
            logoUri = it.toString()
        }
    }

    fun doSave() {
        vm.save(CompanyProfile(
            name          = name,   address    = address, phone     = phone,
            email         = email,  gstin      = gstin,   logoUri   = logoUri,
            invoicePrefix = prefix, defaultTax = tax.toDoubleOrNull() ?: 18.0,
            bankDetails   = bank,   upiId      = upi
        ))
        showSaved = true
    }

    Scaffold(
        topBar = {
            PhoenixTopBar(title = "Company Settings", onBack = onBack, actions = {
                TextButton(onClick = { doSave() }) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            })
        },
        containerColor = Background
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 16.dp, bottom = 32.dp, start = 16.dp, end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showSaved) item {
                Card(
                    shape  = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SuccessLight),
                    border = BorderStroke(1.dp, Success.copy(0.3f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, null, tint = Success)
                        Spacer(Modifier.width(8.dp))
                        Text("Company profile saved!", color = Success, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Logo
            item {
                SectionCard(title = "Brand Logo", icon = Icons.Outlined.Image) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (logoUri.isNotEmpty()) {
                            // FIX: use AsyncImage from Coil instead of wrong androidx.compose.foundation.Image
                            AsyncImage(
                                model             = logoUri,
                                contentDescription = "Logo",
                                modifier          = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        OutlinedButton(onClick = { logoLauncher.launch("image/*") },
                            shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Outlined.Upload, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (logoUri.isEmpty()) "Upload Logo" else "Change Logo")
                        }
                    }
                }
            }

            // Company info
            item {
                SectionCard(title = "Company Info", icon = Icons.Outlined.Business) {
                    PhoenixField(name, { name = it }, "Company Name *", leadingIcon = Icons.Outlined.Business)
                    Spacer(Modifier.height(8.dp))
                    PhoenixField(address, { address = it }, "Address", singleLine = false, maxLines = 2)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhoenixField(phone, { phone = it }, "Phone", Modifier.weight(1f), keyboardType = KeyboardType.Phone)
                        PhoenixField(email, { email = it }, "Email", Modifier.weight(1f), keyboardType = KeyboardType.Email)
                    }
                    Spacer(Modifier.height(8.dp))
                    PhoenixField(gstin, { gstin = it }, "GSTIN", capitalization = KeyboardCapitalization.Characters)
                }
            }

            // Invoice settings
            item {
                SectionCard(title = "Invoice Settings", icon = Icons.Outlined.Receipt) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhoenixField(prefix, { prefix = it }, "Invoice Prefix", Modifier.weight(1f))
                        PhoenixField(tax, { tax = it }, "Default Tax %", Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
                    }
                }
            }

            // Payment
            item {
                SectionCard(title = "Payment Details", icon = Icons.Outlined.AccountBalance) {
                    PhoenixField(bank, { bank = it }, "Bank Account Details", singleLine = false, maxLines = 3)
                    Spacer(Modifier.height(8.dp))
                    PhoenixField(upi, { upi = it }, "UPI ID", keyboardType = KeyboardType.Email)
                }
            }

            item {
                PhoenixButton(
                    text     = "Save Settings",
                    onClick  = { doSave() },
                    modifier = Modifier.fillMaxWidth(),
                    icon     = Icons.Default.Check
                )
            }
        }
    }
}
