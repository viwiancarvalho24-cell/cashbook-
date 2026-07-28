package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroYellow

data class Denomination(val value: Int, val name: String)

val inrDenominations = listOf(
    Denomination(500, "₹500 NOTE"),
    Denomination(200, "₹200 NOTE"),
    Denomination(100, "₹100 NOTE"),
    Denomination(50, "₹50 NOTE"),
    Denomination(20, "₹20 NOTE"),
    Denomination(10, "₹10 NOTE/COIN"),
    Denomination(5, "₹5 COIN"),
    Denomination(2, "₹2 COIN"),
    Denomination(1, "₹1 COIN")
)

@Composable
fun DenominationCounterDialog(
    onDismissRequest: () -> Unit,
    onSaveAndReconcile: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val counts = remember { mutableStateListOf(*Array(inrDenominations.size) { 0 }) }
    val haptic = LocalHapticFeedback.current
    val context = androidx.compose.ui.platform.LocalContext.current

    // Compute total sum
    val totalSum = inrDenominations.foldIndexed(0.0) { index, acc, denom ->
        acc + (denom.value * counts[index])
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .border(width = 3.dp, color = RetroOutline, shape = RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Playful Notebook rings header
                SpiralNotebookHeader(
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = RetroOutline
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PHYSICAL COUNTER",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = RetroOutline
                        )
                        Text(
                            text = "Count cash notes in hand",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RetroOutline.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(
                        onClick = {
                            com.example.ui.components.triggerClickFeedback(context)
                            for (i in counts.indices) {
                                counts[i] = 0
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear counts",
                            tint = RetroOutline
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable denomination list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(inrDenominations) { index, denom ->
                        val count = counts[index]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 2.dp, color = RetroOutline, shape = RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Denomination details
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Text(
                                        text = denom.name,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = RetroOutline
                                    )
                                    Text(
                                        text = "SUBTOTAL: ₹${denom.value * count}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Interactive counter keys
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.weight(1.8f)
                                ) {
                                    IconButton(
                                        onClick = {
                                            com.example.ui.components.triggerClickFeedback(context)
                                            if (count > 0) counts[index] = count - 1
                                        },
                                        modifier = Modifier.testTag("decrement_denom_${denom.value}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "Minus",
                                            tint = RetroOutline
                                        )
                                    }

                                    // Custom input box with notebook typewriter style
                                    OutlinedTextField(
                                        value = if (count == 0) "" else count.toString(),
                                        onValueChange = { input ->
                                            val numericValue = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                                            counts[index] = numericValue
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = RetroOutline,
                                            unfocusedBorderColor = RetroOutline,
                                            focusedContainerColor = MaterialTheme.colorScheme.background,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                                        ),
                                        modifier = Modifier
                                            .width(64.dp)
                                            .height(48.dp)
                                            .testTag("input_denom_${denom.value}"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = RetroOutline
                                        ),
                                        placeholder = {
                                            Text(
                                                "0",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = RetroOutline.copy(alpha = 0.3f)
                                            )
                                        }
                                    )

                                    IconButton(
                                        onClick = {
                                            com.example.ui.components.triggerCoinFeedback(context)
                                            counts[index] = count + 1
                                        },
                                        modifier = Modifier.testTag("increment_denom_${denom.value}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Plus",
                                            tint = RetroOutline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Playful Register Footer Banner displaying sum
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(width = 2.5.dp, color = RetroOutline, shape = RoundedCornerShape(14.dp))
                        .background(color = RetroYellow, shape = RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL PHYSICAL CASH:",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                            color = RetroOutline
                        )
                        Text(
                            text = "₹${totalSum.toInt()}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = RetroOutline
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            com.example.ui.components.triggerClickFeedback(context)
                            onDismissRequest()
                        },
                        modifier = Modifier.testTag("cancel_reconciliation_button")
                    ) {
                        Text(
                            "CANCEL",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = RetroOutline.copy(alpha = 0.6f)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))

                    Box {
                        // Offset solid shadow
                        Box(
                            modifier = Modifier
                                .width(160.dp)
                                .height(44.dp)
                                .offset(4.dp, 4.dp)
                                .background(color = RetroOutline, shape = RoundedCornerShape(10.dp))
                        )
                        // Button foreground
                        Button(
                            onClick = {
                                triggerPowerfulHaptic(haptic)
                                onSaveAndReconcile(totalSum)
                                onDismissRequest()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            border = androidx.compose.foundation.BorderStroke(2.dp, RetroOutline),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .width(160.dp)
                                .height(44.dp)
                                .testTag("save_reconciliation_button")
                        ) {
                            Text(
                                "SAVE & RECONCILE",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
