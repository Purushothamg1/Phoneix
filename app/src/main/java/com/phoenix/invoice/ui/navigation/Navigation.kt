package com.phoenix.invoice.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.phoenix.invoice.ui.screens.*

sealed class Screen(val route: String) {
    object Dashboard     : Screen("dashboard")
    object CreateInvoice : Screen("create_invoice?invoiceId={invoiceId}") {
        fun route(id: Long = 0) = "create_invoice?invoiceId=$id"
    }
    object InvoiceDetail : Screen("invoice_detail/{invoiceId}") {
        fun route(id: Long) = "invoice_detail/$id"
    }
    object History       : Screen("history")
    object Customers     : Screen("customers")
    object Settings      : Screen("settings")
}

@Composable
fun PhoenixNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController  = navController,
        startDestination = Screen.Dashboard.route,
        modifier       = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNewInvoice    = { navController.navigate(Screen.CreateInvoice.route()) },
                onOpenHistory   = { navController.navigate(Screen.History.route) },
                onOpenCustomers = { navController.navigate(Screen.Customers.route) },
                onOpenSettings  = { navController.navigate(Screen.Settings.route) },
                onOpenInvoice   = { id -> navController.navigate(Screen.InvoiceDetail.route(id)) }
            )
        }
        composable(
            route     = Screen.CreateInvoice.route,
            arguments = listOf(navArgument("invoiceId") {
                type         = NavType.LongType
                defaultValue = 0L
            })
        ) { back ->
            val invoiceId = back.arguments?.getLong("invoiceId") ?: 0L
            CreateInvoiceScreen(
                editInvoiceId = if (invoiceId == 0L) null else invoiceId,
                onBack        = { navController.popBackStack() },
                onSaved       = { id ->
                    navController.popBackStack()
                    navController.navigate(Screen.InvoiceDetail.route(id))
                }
            )
        }
        composable(
            route     = Screen.InvoiceDetail.route,
            arguments = listOf(navArgument("invoiceId") { type = NavType.LongType })
        ) { back ->
            val id = back.arguments!!.getLong("invoiceId")
            InvoiceDetailScreen(
                invoiceId = id,
                onBack    = { navController.popBackStack() },
                onEdit    = { navController.navigate(Screen.CreateInvoice.route(id)) }
            )
        }
        composable(Screen.History.route)   {
            HistoryScreen(
                onBack          = { navController.popBackStack() },
                onOpenInvoice   = { id -> navController.navigate(Screen.InvoiceDetail.route(id)) },
                onNewInvoice    = { navController.navigate(Screen.CreateInvoice.route()) }
            )
        }
        composable(Screen.Customers.route) {
            CustomersScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route)  {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
