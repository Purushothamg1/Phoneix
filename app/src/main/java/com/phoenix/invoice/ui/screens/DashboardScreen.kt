package com.phoenix.invoice.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.phoenix.invoice.PhoenixApp
import com.phoenix.invoice.ui.components.*
import com.phoenix.invoice.ui.theme.*
import com.phoenix.invoice.ui.viewmodel.DashboardViewModel
import com.phoenix.invoice.ui.viewmodel.DashboardViewModelFactory
import com.phoenix.invoice.utils.*

@Composable
fun DashboardScreen(
    onNewInvoice:    () -> Unit,
    onOpenHistory:   () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenSettings:  () -> Unit,
    onOpenInvoice:   (Long) -> Unit
) {
    val ctx  = LocalContext.current
    val repo = (ctx.applicationContext as PhoenixApp).repository
    val vm: DashboardViewModel = viewModel(factory = DashboardViewModelFactory(repo))

    val stats   by vm.stats.collectAsState()
    val company by vm.company.collectAsState()
    val recent  by vm.recentInvoices.collectAsState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(PhoenixNavy, PhoenixDeepBlue)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier              = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "🔥 Phoenix Invoice",
                            color      = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp
                        )
                        Text(
                            company?.name?.ifEmpty { "Tap Settings to set up your company" } ?: "Loading...",
                            color    = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, "Settings", tint = Color.White)
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick        = onNewInvoice,
                icon           = { Icon(Icons.Default.Add, null) },
                text           = { Text("New Invoice", fontWeight = FontWeight.Bold) },
                containerColor = PhoenixRed,
                contentColor   = Color.White
            )
        },
        containerColor = Background
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top    = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding() + 88.dp,
                start  = 16.dp,
                end    = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats row 1
            item {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label    = "Total Revenue",
                        value    = stats.totalRevenue.toRupee(),
                        icon     = Icons.Outlined.TrendingUp,
                        color    = Success,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label    = "Pending",
                        value    = stats.totalPending.toRupee(),
                        icon     = Icons.Outlined.PendingActions,
                        color    = Warning,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Stats row 2
            item {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label    = "Invoices",
                        value    = "${stats.totalInvoices}",
                        icon     = Icons.Outlined.Receipt,
                        color    = PhoenixRed,
                        modifier = Modifier.weight(1f),
                        onClick  = onOpenHistory
                    )
                    StatCard(
                        label    = "Customers",
                        value    = "Manage",
                        icon     = Icons.Outlined.People,
                        color    = PhoenixDeepBlue,
                        modifier = Modifier.weight(1f),
                        onClick  = onOpenCustomers
                    )
                }
            }

            // Quick actions
            item {
                Card(
                    shape     = RoundedCornerShape(16.dp),
                    colors    = CardDefaults.cardColors(containerColor = Color.White),
                    border    = BorderStroke(1.dp, CardBorder),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            Triple(Icons.Outlined.Receipt,  "History",   onOpenHistory),
                            Triple(Icons.Outlined.People,   "Customers", onOpenCustomers),
                            Triple(Icons.Outlined.Settings, "Settings",  onOpenSettings)
                        ).forEach { (icon, label, action) ->
                            Column(
                                modifier            = Modifier
                                    .weight(1f)
                                    .clickable(onClick = action)
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(icon, null, tint = PhoenixNavy, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(label, fontSize = 11.sp, color = OnSurfaceVar)
                            }
                        }
                    }
                }
            }

            // Recent invoices header
            item {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Invoices",
                        fontWeight = FontWeight.Bold,
                        style      = MaterialTheme.typography.titleMedium,
                        color      = OnSurface
                    )
                    TextButton(onClick = onOpenHistory) {
                        Text("See all", color = PhoenixRed, fontSize = 13.sp)
                    }
                }
            }

            if (recent.isEmpty()) {
                item {
                    EmptyState(
                        icon    = Icons.Outlined.Receipt,
                        message = "No invoices yet",
                        sub     = "Tap + to create your first invoice"
                    )
                }
            } else {
                items(recent, key = { it.id }) { invoice ->
                    InvoiceListItem(
                        invoiceNumber = invoice.invoiceNumber,
                        customerName  = invoice.customerName,
                        amount        = invoice.grandTotal.toRupee(),
                        date          = invoice.invoiceDate.toDisplayDate(),
                        status        = invoice.status,
                        onClick       = { onOpenInvoice(invoice.id) }
                    )
                }
            }
        }
    }
}
