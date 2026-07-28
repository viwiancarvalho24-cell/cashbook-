package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DebtItem
import com.example.ui.components.AddDebtDialog
import com.example.ui.components.HandDrawnStar
import com.example.ui.components.playRetroClickSound
import com.example.ui.components.playRetroCoinSound
import com.example.ui.components.scribblyBorder
import com.example.ui.components.triggerPowerfulHaptic
import com.example.ui.theme.RetroCoral
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.RetroYellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DebtTabContent(
    debts: List<DebtItem>,
    totalOwedToMe: Double,
    totalIOwe: Double,
    onAddDebt: (personName: String, amount: Double, type: String, note: String, dueDate: String) -> Unit,
    onToggleSettled: (debt: DebtItem, recordAsCashTransaction: Boolean) -> Unit,
    onDeleteDebt: (debt: DebtItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterStatus by remember { mutableStateOf("ALL") } // "ALL", "PENDING", "SETTLED"
    var showAddDialog by remember { mutableStateOf(false) }
    var addDebtTypeSelected by remember { mutableStateOf("LENT") } // "LENT" or "BORROWED"
    var debtToToggle by remember { mutableStateOf<DebtItem?>(null) }
    var debtToDelete by remember { mutableStateOf<DebtItem?>(null) }
    var recordInWalletOnSettle by remember { mutableStateOf(true) }

    val haptic = LocalHapticFeedback.current

    val filteredDebts = remember(debts, filterStatus) {
        debts.filter { item ->
            when (filterStatus) {
                "PENDING" -> !item.isSettled
                "SETTLED" -> item.isSettled
                else -> true
            }
        }
    }

    val netPosition = totalOwedToMe - totalIOwe

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // Top Title
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Handshake,
                            contentDescription = null,
                            tint = RetroOutline,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "DEBT TRACKER",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp
                            ),
                            color = RetroOutline
                        )
                    }
                    HandDrawnStar(modifier = Modifier.size(20.dp), color = RetroYellow)
                }

                Text(
                    text = "Track borrowed & lent cash with friends, family or shops",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = RetroOutline.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // SUMMARY CARDS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // OWED TO ME (LENT)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .scribblyBorder(color = RetroOutline, strokeWidth = 1.8.dp, cornerRadius = 14.dp)
                            .background(RetroTeal.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "OWED TO ME",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                ),
                                color = RetroTeal
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹${String.format("%.2f", totalOwedToMe)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                ),
                                color = RetroOutline
                            )
                        }
                    }

                    // I OWE (BORROWED)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .scribblyBorder(color = RetroOutline, strokeWidth = 1.8.dp, cornerRadius = 14.dp)
                            .background(RetroCoral.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "I OWE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                ),
                                color = RetroCoral
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹${String.format("%.2f", totalIOwe)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                ),
                                color = RetroOutline
                            )
                        }
                    }

                    // NET POSITION
                    val netColor = if (netPosition >= 0) RetroTeal else RetroCoral
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .scribblyBorder(color = RetroOutline, strokeWidth = 1.8.dp, cornerRadius = 14.dp)
                            .background(RetroYellow.copy(alpha = 0.15f), shape = RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "NET BALANCE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                ),
                                color = RetroOutline
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${if (netPosition >= 0) "+" else ""}₹${String.format("%.2f", netPosition)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                ),
                                color = netColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // GREEN & RED ACTION BUTTONS (LIKE MAIN DASHBOARD PAGE)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // GREEN BUTTON: OWED TO ME (LENT)
                    Box(modifier = Modifier.weight(1f)) {
                        // 3D Shadow
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .offset(4.dp, 4.dp)
                                .background(
                                    color = RetroOutline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        )
                        // Foreground Button
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .background(
                                    color = RetroTeal,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .scribblyBorder(
                                    color = RetroOutline,
                                    strokeWidth = 2.dp,
                                    cornerRadius = 14.dp
                                )
                                .clickable {
                                    triggerPowerfulHaptic(haptic)
                                    playRetroCoinSound()
                                    addDebtTypeSelected = "LENT"
                                    showAddDialog = true
                                }
                                .padding(10.dp)
                                .testTag("add_debt_lent_button"),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "Owed To Me",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "OWED TO ME (+)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // RED BUTTON: I OWE (BORROWED)
                    Box(modifier = Modifier.weight(1f)) {
                        // 3D Shadow
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .offset(4.dp, 4.dp)
                                .background(
                                    color = RetroOutline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        )
                        // Foreground Button
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .background(
                                    color = RetroCoral,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .scribblyBorder(
                                    color = RetroOutline,
                                    strokeWidth = 2.dp,
                                    cornerRadius = 14.dp
                                )
                                .clickable {
                                    triggerPowerfulHaptic(haptic)
                                    playRetroCoinSound()
                                    addDebtTypeSelected = "BORROWED"
                                    showAddDialog = true
                                }
                                .padding(10.dp)
                                .testTag("add_debt_borrowed_button"),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "I Owe",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "I OWE (-)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // FILTER PILLS BAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FILTER:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        ),
                        color = RetroOutline.copy(alpha = 0.6f)
                    )
                    listOf("ALL", "PENDING", "SETTLED").forEach { label ->
                        val isSelected = filterStatus == label
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) RetroYellow else Color.White,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = RetroOutline,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    triggerPowerfulHaptic(haptic)
                                    filterStatus = label
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("filter_debt_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                ),
                                color = RetroOutline
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        // DEBT LIST
        if (filteredDebts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                        .scribblyBorder(color = RetroOutline.copy(alpha = 0.3f), strokeWidth = 2.dp, cornerRadius = 16.dp)
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Handshake,
                            contentDescription = null,
                            tint = RetroOutline.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No debt records found!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = RetroOutline
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap 'OWED TO ME (+)' or 'I OWE (-)' to record cash lent or borrowed.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = RetroOutline.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredDebts, key = { it.id }) { debt ->
                DebtItemCard(
                    debt = debt,
                    onToggle = { debtToToggle = debt },
                    onDelete = { debtToDelete = debt },
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .testTag("debt_item_${debt.id}")
                )
            }
        }
    }

    // ADD DEBT DIALOG
    if (showAddDialog) {
        AddDebtDialog(
            initialType = addDebtTypeSelected,
            onDismissRequest = { showAddDialog = false },
            onSaveDebt = { personName, amount, type, note, dueDate ->
                onAddDebt(personName, amount, type, note, dueDate)
            }
        )
    }

    // TOGGLE SETTLED CONFIRMATION DIALOG
    if (debtToToggle != null) {
        val debt = debtToToggle!!
        val isSettlingNow = !debt.isSettled
        AlertDialog(
            onDismissRequest = { debtToToggle = null },
            title = {
                Text(
                    text = if (isSettlingNow) "SETTLE DEBT?" else "MARK UNSETTLED?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = RetroOutline
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isSettlingNow)
                            "Marking debt of ₹${debt.amount} with ${debt.personName} as settled."
                        else
                            "Marking debt of ₹${debt.amount} with ${debt.personName} as pending again.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = RetroOutline
                    )
                    if (isSettlingNow) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RetroYellow.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, RetroOutline, shape = RoundedCornerShape(8.dp))
                                .clickable { recordInWalletOnSettle = !recordInWalletOnSettle }
                                .padding(8.dp)
                        ) {
                            Checkbox(
                                checked = recordInWalletOnSettle,
                                onCheckedChange = { recordInWalletOnSettle = it },
                                colors = CheckboxDefaults.colors(checkedColor = RetroOutline)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (debt.type == "LENT")
                                    "Record +₹${debt.amount} CASH IN to your wallet balance"
                                else
                                    "Record -₹${debt.amount} CASH OUT from your wallet balance",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = RetroOutline
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerPowerfulHaptic(haptic)
                        playRetroCoinSound()
                        onToggleSettled(debt, isSettlingNow && recordInWalletOnSettle)
                        debtToToggle = null
                    }
                ) {
                    Text(
                        text = if (isSettlingNow) "YES, SETTLE IT!" else "RE-OPEN DEBT",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = RetroTeal
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { debtToToggle = null }) {
                    Text(
                        text = "CANCEL",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = RetroOutline
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.border(2.dp, RetroOutline, shape = RoundedCornerShape(16.dp))
        )
    }

    // DELETE DEBT CONFIRMATION DIALOG
    if (debtToDelete != null) {
        val debt = debtToDelete!!
        AlertDialog(
            onDismissRequest = { debtToDelete = null },
            title = {
                Text(
                    text = "DELETE DEBT RECORD?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = RetroOutline
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete the debt record for ${debt.personName} (₹${debt.amount})?",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = RetroOutline
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerPowerfulHaptic(haptic)
                        playRetroClickSound()
                        onDeleteDebt(debt)
                        debtToDelete = null
                    }
                ) {
                    Text(
                        text = "DELETE",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = RetroCoral
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { debtToDelete = null }) {
                    Text(
                        text = "CANCEL",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = RetroOutline
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.border(2.dp, RetroOutline, shape = RoundedCornerShape(16.dp))
        )
    }
}

@Composable
fun DebtItemCard(
    debt: DebtItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val dateFormat = remember { SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()) }
    val formattedDate = remember(debt.timestamp) { dateFormat.format(Date(debt.timestamp)) }

    val isLent = debt.type == "LENT"
    val accentColor = if (isLent) RetroTeal else RetroCoral

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scribblyBorder(color = RetroOutline, strokeWidth = 1.8.dp, cornerRadius = 14.dp)
            .background(
                color = if (debt.isSettled) Color(0xFFF7F7F7) else Color.White,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Person Avatar Icon
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(accentColor.copy(alpha = 0.15f), shape = CircleShape)
                            .border(1.5.dp, RetroOutline, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = RetroOutline,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = debt.personName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                textDecoration = if (debt.isSettled) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = RetroOutline
                        )
                        Text(
                            text = if (isLent) "Lent to person" else "Borrowed from person",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            color = RetroOutline.copy(alpha = 0.5f)
                        )
                    }
                }

                // Amount
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${String.format("%.2f", debt.amount)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            textDecoration = if (debt.isSettled) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (debt.isSettled) RetroOutline.copy(alpha = 0.5f) else accentColor
                    )
                    // Type Badge
                    Box(
                        modifier = Modifier
                            .background(accentColor, shape = RoundedCornerShape(4.dp))
                            .border(1.dp, RetroOutline, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (isLent) "OWED TO ME" else "I OWE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                color = Color.White
                            )
                        )
                    }
                }
            }

            if (debt.note.isNotBlank() || debt.dueDate.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (debt.note.isNotBlank()) {
                        Text(
                            text = "Note: ${debt.note}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = RetroOutline.copy(alpha = 0.7f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (debt.dueDate.isNotBlank()) {
                        Text(
                            text = "Due: ${debt.dueDate}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            color = RetroCoral
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Actions Row: Settle Toggle + Date + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Settle Button
                Box(
                    modifier = Modifier
                        .background(
                            color = if (debt.isSettled) RetroTeal.copy(alpha = 0.2f) else RetroYellow,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(1.5.dp, RetroOutline, shape = RoundedCornerShape(8.dp))
                        .clickable {
                            triggerPowerfulHaptic(haptic)
                            onToggle()
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("toggle_settle_${debt.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = RetroOutline,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (debt.isSettled) "SETTLED ✓" else "MARK SETTLED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            color = RetroOutline
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = RetroOutline.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            triggerPowerfulHaptic(haptic)
                            onDelete()
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("delete_debt_${debt.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Debt",
                            tint = RetroCoral,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
