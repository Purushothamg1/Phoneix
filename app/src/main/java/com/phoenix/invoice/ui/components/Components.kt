package com.phoenix.invoice.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoenix.invoice.ui.theme.*

// ─────────────────────────────────────────────────────────────────────────────
// SECTION CARD
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border    = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment    = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = PhoenixRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold, color = PhoenixNavy)
                }
                trailing?.invoke()
            }
            content()
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PHOENIX TEXT FIELD
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PhoenixField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Words,
    onImeAction: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    isError: Boolean = false,
    readOnly: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label, fontSize = 12.sp) },
        placeholder   = if (placeholder.isNotEmpty()) {{ Text(placeholder, fontSize = 13.sp) }} else null,
        modifier      = modifier.fillMaxWidth(),
        singleLine    = singleLine,
        maxLines      = maxLines,
        isError       = isError,
        readOnly      = readOnly,
        enabled       = enabled,
        leadingIcon   = leadingIcon?.let { { Icon(it, null, modifier = Modifier.size(18.dp)) } },
        trailingIcon  = trailingIcon,
        keyboardOptions = KeyboardOptions(
            keyboardType   = keyboardType,
            imeAction      = imeAction,
            capitalization = capitalization
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction?.invoke() },
            onDone = { onImeAction?.invoke() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = PhoenixRed,
            focusedLabelColor    = PhoenixRed,
            unfocusedBorderColor = DividerColor,
            unfocusedLabelColor  = OnSurfaceVar
        ),
        shape = RoundedCornerShape(10.dp)
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// STAT CARD  (Dashboard)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier  = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border    = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = OnSurface, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Text(label, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVar)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// STATUS BADGE
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun StatusBadge(status: String) {
    val (bg, fg, label) = when (status.uppercase()) {
        "PAID"    -> Triple(SuccessLight, Success, "Paid")
        "PARTIAL" -> Triple(WarningLight, Warning, "Partial")
        else      -> Triple(Color(0xFFFFEBEE), ErrorRed, "Unpaid")
    }
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = fg)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PRIMARY BUTTON
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PhoenixButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    loading: Boolean = false,
    enabled: Boolean = true,
    color: Color = PhoenixRed
) {
    Button(
        onClick  = onClick,
        modifier = modifier.height(52.dp),
        enabled  = enabled && !loading,
        shape    = RoundedCornerShape(14.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier  = Modifier.size(20.dp),
                color     = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            if (icon != null) {
                Icon(icon, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// TOP APP BAR
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PhoenixTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(title, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge)
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back")
                }
            }
        },
        actions  = actions,
        colors   = TopAppBarDefaults.topAppBarColors(
            containerColor    = PhoenixNavy,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor     = Color.White
        )
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// INVOICE LIST ITEM ROW
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun InvoiceListItem(
    invoiceNumber: String,
    customerName: String,
    amount: String,
    date: String,
    status: String,
    onClick: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border    = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier             = Modifier.padding(14.dp),
            verticalAlignment    = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(44.dp)
                    .background(PhoenixRed.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Receipt, null, tint = PhoenixRed, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(invoiceNumber, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold, color = OnSurface)
                Text(customerName, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVar,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(date, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVar)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(amount, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold, color = PhoenixNavy)
                Spacer(Modifier.height(4.dp))
                StatusBadge(status)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// EMPTY STATE
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun EmptyState(icon: ImageVector, message: String, sub: String = "") {
    Column(
        modifier              = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment   = Alignment.CenterHorizontally
    ) {
        Box(
            modifier         = Modifier
                .size(80.dp)
                .background(PhoenixRed.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = PhoenixRed.copy(alpha = 0.5f), modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(message, style = MaterialTheme.typography.titleMedium,
            color = OnSurface, fontWeight = FontWeight.SemiBold)
        if (sub.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(sub, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVar)
        }
    }
}
