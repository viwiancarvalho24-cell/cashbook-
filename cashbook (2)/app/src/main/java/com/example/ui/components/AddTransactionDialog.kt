package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.RetroCoral
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.RetroYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    onDismissRequest: () -> Unit,
    onSaveTransaction: (amount: Double, type: String, category: String, note: String) -> Unit,
    modifier: Modifier = Modifier,
    initialIsIncome: Boolean = false
) {
    var amountStr by remember { mutableStateOf("") }
    val parsedAmount = amountStr.toDoubleOrNull() ?: 0.0
    var isIncome by remember { mutableStateOf(initialIsIncome) } // Use initial selection (Income vs Outflow)
    var typedItemName by remember { mutableStateOf("") } // Replace category chips selector with custom text field
    var note by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val focusRequester = remember { FocusRequester() }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // Dialogue background surface formatted per Doodle design
        Surface(
            modifier = modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(rememberScrollState())
                .scribblyBorder(color = RetroOutline, strokeWidth = 3.dp, cornerRadius = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Playful spiral binder visual effect inside the dialog sheet
                SpiralNotebookHeader(
                    modifier = Modifier.padding(bottom = 12.dp),
                    color = RetroOutline
                )

                // Title with a neon scribble highlight behind it!
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ScribbleHighlight(
                        highlightColor = RetroYellow.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "NEW ENTRY",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            ),
                            color = RetroOutline
                        )
                    }
                    
                    // Cute little curly loop scribble next to title
                    HandDrawnCurlyLoop(
                        modifier = Modifier.size(36.dp),
                        color = RetroOutline
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                // Large play-segmented control for selecting Cash In / Out
                // Styled with scribblyBorder!
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .scribblyBorder(color = RetroOutline, strokeWidth = 2.5.dp, cornerRadius = 12.dp)
                        .background(color = Color.White, shape = RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Outflow Toggle button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(
                                color = if (!isIncome) RetroCoral else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                triggerPowerfulHaptic(haptic)
                                isIncome = false
                            }
                            .padding(vertical = 6.dp)
                            .testTag("toggle_cash_out"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CASH OUT (-)",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (!isIncome) Color.White else RetroOutline.copy(alpha = 0.6f)
                            )
                        )
                    }

                    // Inflow Toggle button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(
                                color = if (isIncome) RetroTeal else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                triggerPowerfulHaptic(haptic)
                                isIncome = true
                            }
                            .padding(vertical = 6.dp)
                            .testTag("toggle_cash_in"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CASH IN (+)",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isIncome) Color.White else RetroOutline.copy(alpha = 0.6f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Amount Text Input (Styled with custom scribbly border)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) {
                            if (input.count { it == '.' } <= 1) {
                                amountStr = input
                                errorMessage = ""
                            }
                        }
                    },
                    label = {
                        Text(
                            "AMOUNT (INR)",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    placeholder = {
                        Text(
                            "0.00",
                            style = MaterialTheme.typography.bodyLarge.copy(color = RetroOutline.copy(alpha = 0.3f))
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CurrencyRupee,
                            contentDescription = "Rupee",
                            tint = RetroOutline
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedLabelColor = RetroOutline,
                        unfocusedLabelColor = RetroOutline,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .scribblyBorder(color = RetroOutline, strokeWidth = 2.dp, cornerRadius = 12.dp)
                        .testTag("amount_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RetroCoral,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Dynamic title for what they are typing based on CASH OUT vs CASH IN
                val purchaseLabel = if (isIncome) "WHERE IS THE CASH FROM? (TYPED)" else "WHAT DID YOU BUY? (TYPED)"
                val purchasePlaceholder = if (isIncome) "e.g., Salary, Gift, Allowance, ATM" else "e.g., Coffee, Lunch, Groceries, Movie"

                // Label with small scribbled underline
                Column {
                    Text(
                        text = purchaseLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = RetroOutline
                    )
                    ScribbleLineUnder(
                        modifier = Modifier
                            .width(160.dp)
                            .height(6.dp)
                            .padding(top = 1.dp),
                        color = if (isIncome) RetroTeal else RetroCoral,
                        strokeWidth = 2.5.dp
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))

                // The primary Typing text input field to replace old chips category selector
                OutlinedTextField(
                    value = typedItemName,
                    onValueChange = { 
                        typedItemName = it
                        if (it.isNotEmpty()) errorMessage = ""
                    },
                    label = {
                        Text(
                            "DESCRIPTION",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    placeholder = {
                        Text(
                            text = purchasePlaceholder,
                            style = MaterialTheme.typography.bodyMedium.copy(color = RetroOutline.copy(alpha = 0.4f))
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedLabelColor = RetroOutline,
                        unfocusedLabelColor = RetroOutline,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scribblyBorder(color = RetroOutline, strokeWidth = 2.dp, cornerRadius = 12.dp)
                        .testTag("category_input"), // Keep it test-tag friendly
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Playful Memo description (Optional)
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = {
                        Text(
                            "EXTRA NOTE (OPTIONAL)",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    placeholder = {
                        Text(
                            "e.g., details, remarks, etc.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = RetroOutline.copy(alpha = 0.3f))
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedLabelColor = RetroOutline,
                        unfocusedLabelColor = RetroOutline,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scribblyBorder(color = RetroOutline, strokeWidth = 1.5.dp, cornerRadius = 12.dp)
                        .testTag("note_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Custom dialogue buttons with retro solid shadow effect and scribbly design
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cute little heart doodle at bottom left of the button row
                    Box(modifier = Modifier.size(32.dp)) {
                        HandDrawnHeart(
                            modifier = Modifier.size(32.dp),
                            color = RetroCoral
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                triggerPowerfulHaptic(haptic)
                                onDismissRequest()
                            },
                            modifier = Modifier.testTag("cancel_transaction_button")
                        ) {
                            Text(
                                text = "CANCEL",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = RetroOutline.copy(alpha = 0.7f)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Solid Shadow style button with scribbly border overlay
                        Box {
                            // Offset shadow
                            Box(
                                modifier = Modifier
                                    .width(160.dp)
                                    .height(48.dp)
                                    .offset(4.dp, 4.dp)
                                    .background(color = RetroOutline, shape = RoundedCornerShape(12.dp))
                            )
                            // Foreground button
                            Button(
                                onClick = {
                                    triggerPowerfulHaptic(haptic)
                                    val amount = amountStr.toDoubleOrNull()
                                    if (amount == null || amount <= 0.0) {
                                        errorMessage = "Enter valid amount (> 0)"
                                    } else if (typedItemName.isBlank()) {
                                        errorMessage = if (isIncome) "Enter cash source!" else "Enter what you bought!"
                                    } else {
                                        onSaveTransaction(
                                            amount,
                                            if (isIncome) "IN" else "OUT",
                                            typedItemName.trim(),
                                            note.trim()
                                        )
                                        onDismissRequest()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isIncome) RetroTeal else RetroCoral,
                                    contentColor = Color.White
                                ),
                                border = androidx.compose.foundation.BorderStroke(2.dp, RetroOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .width(160.dp)
                                    .height(48.dp)
                                    .scribblyBorder(color = RetroOutline, strokeWidth = 2.dp, cornerRadius = 12.dp)
                                    .testTag("save_transaction_button")
                            ) {
                                Text(
                                    text = "ADD TRANSACTION",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Black,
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
}

fun parseCashComposition(noteText: String): List<Triple<Int, Int, Boolean>> {
    val startIndex = noteText.lastIndexOf("[cash:")
    if (startIndex == -1) return emptyList()
    val endIndex = noteText.indexOf("]", startIndex)
    if (endIndex == -1) return emptyList()
    
    val content = noteText.substring(startIndex + 6, endIndex)
    if (content.isBlank()) return emptyList()
    
    val result = mutableListOf<Triple<Int, Int, Boolean>>()
    val items = content.split(",")
    for (item in items) {
        try {
            val parts = item.split("x")
            if (parts.size == 2) {
                val denomParts = parts[0].split(":")
                val value = denomParts[0].toInt()
                val isNote = denomParts.getOrNull(1) == "n"
                val count = parts[1].toInt()
                result.add(Triple(value, count, isNote))
            }
        } catch (e: Exception) {
            // Safe fallback
        }
    }
    return result
}

fun cleanUserNote(noteText: String): String {
    val startIndex = noteText.lastIndexOf("[cash:")
    if (startIndex == -1) return noteText
    val endIndex = noteText.indexOf("]", startIndex)
    if (endIndex == -1) return noteText
    
    val before = noteText.substring(0, startIndex).trim()
    val after = noteText.substring(endIndex + 1).trim()
    return if (before.isEmpty()) after else if (after.isEmpty()) before else "$before $after"
}

@Composable
fun CashCompositionView(amount: Double, modifier: Modifier = Modifier) {
    val breakdown = remember(amount) {
        val result = mutableListOf<Triple<Int, Int, Boolean>>() // value, count, isNote
        var remaining = amount.toInt()
        if (remaining > 0) {
            val visualDenominations = listOf(
                Triple(500, 1, true),   // 500 Note
                Triple(200, 1, true),   // 200 Note
                Triple(100, 1, true),   // 100 Note
                Triple(50, 1, true),    // 50 Note
                Triple(20, 1, true),    // 20 Note
                Triple(10, 1, true),    // 10 Note
                Triple(20, 1, false),   // 20 Coin
                Triple(10, 1, false),   // 10 Coin
                Triple(5, 1, false),    // 5 Coin
                Triple(2, 1, false),    // 2 Coin
                Triple(1, 1, false)     // 1 Coin
            )
            val added = mutableSetOf<Pair<Int, Boolean>>()
            for (denom in visualDenominations) {
                val value = denom.first
                val isNote = denom.third
                val pair = Pair(value, isNote)
                if (pair in added) continue
                val count = remaining / value
                if (count > 0) {
                    result.add(Triple(value, count, isNote))
                    remaining %= value
                    added.add(pair)
                }
            }
        }
        result
    }

    if (breakdown.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .scribblyBorder(color = RetroOutline, strokeWidth = 1.5.dp, cornerRadius = 12.dp)
            .background(color = RetroYellow.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "PHYSICAL CASH BREAKDOWN",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, fontSize = 11.sp),
                color = RetroOutline
            )
            HandDrawnStar(modifier = Modifier.size(12.dp), color = RetroYellow)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            breakdown.forEach { (value, count, isNote) ->
                if (isNote) {
                    IndianNoteView(value = value, count = count)
                } else {
                    IndianCoinView(value = value, count = count)
                }
            }
        }
    }
}

@Composable
fun IndianNoteView(value: Int, count: Int, modifier: Modifier = Modifier) {
    val noteColor = when (value) {
        500 -> Color(0xFFE5E0D8) // Stone Grey
        200 -> Color(0xFFFBE4C4) // Bright Orange-Yellow
        100 -> Color(0xFFDFE2F7) // Lavender
        50 -> Color(0xFFD6F3F5)  // Fluorescent Blue
        20 -> Color(0xFFFDE1DF)  // Greenish Yellow / Light Peach
        10 -> Color(0xFFEDDFC6)  // Chocolate Brown
        else -> Color(0xFFEAEAEA)
    }

    Box(
        modifier = modifier
            .width(160.dp)
            .height(84.dp)
            .background(noteColor, shape = RoundedCornerShape(6.dp))
            .border(2.dp, RetroOutline, shape = RoundedCornerShape(6.dp))
            .padding(4.dp)
    ) {
        // Inner design of the note to make it look "real"
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(0.75.dp, RetroOutline.copy(alpha = 0.3f), shape = RoundedCornerShape(4.dp))
                .padding(4.dp)
        ) {
            // "RESERVE BANK OF INDIA" Header
            Text(
                text = "RESERVE BANK OF INDIA",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 6.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                ),
                color = RetroOutline.copy(alpha = 0.8f),
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Gandhi watermark oval on the left
            Box(
                modifier = Modifier
                    .size(28.dp, 44.dp)
                    .align(Alignment.CenterStart)
                    .background(Color.White.copy(alpha = 0.45f), shape = RoundedCornerShape(50))
                    .border(0.5.dp, RetroOutline.copy(alpha = 0.2f), shape = RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                // Gandhi glasses watermark representation
                Text(
                    text = "👓",
                    fontSize = 10.sp,
                    color = RetroOutline.copy(alpha = 0.3f)
                )
            }

            // Security Thread (Dashed vertical line)
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .offset(x = 100.dp)
                    .background(Color(0xFF0F8C7F).copy(alpha = 0.8f)) // Metallic green
            )

            // Value text
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "₹$value",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    ),
                    color = RetroOutline
                )
                Text(
                    text = "RUPEES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RetroOutline.copy(alpha = 0.6f)
                )
            }

            // Bottom Left Ashoka Pillar or small detail
            Text(
                text = "🏛️",
                fontSize = 8.sp,
                modifier = Modifier.align(Alignment.BottomStart)
            )

            // Badge for Count "x Count"
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp))
                    .border(1.dp, RetroOutline, shape = RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "x$count",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 8.sp,
                        color = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun IndianCoinView(value: Int, count: Int, modifier: Modifier = Modifier) {
    val isBimetallic = value == 20 || value == 10
    val coinSize = when (value) {
        20 -> 64.dp
        10 -> 58.dp
        5 -> 52.dp
        2 -> 46.dp
        1 -> 40.dp
        else -> 44.dp
    }

    Box(
        modifier = modifier
            .size(coinSize + 16.dp), // Extra space for count badge
        contentAlignment = Alignment.Center
    ) {
        if (isBimetallic) {
            // Outer golden ring
            Box(
                modifier = Modifier
                    .size(coinSize)
                    .background(Color(0xFFF3C65F), shape = RoundedCornerShape(50))
                    .border(2.dp, RetroOutline, shape = RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                // Inner silver disc
                Box(
                    modifier = Modifier
                        .size(coinSize - 16.dp)
                        .background(Color(0xFFE2E4E7), shape = RoundedCornerShape(50))
                        .border(1.dp, RetroOutline.copy(alpha = 0.5f), shape = RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "₹$value",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        ),
                        color = RetroOutline
                    )
                }
            }
        } else {
            // Single-metal coin
            val coinColor = when (value) {
                5 -> Color(0xFFEBD29B) // Warm golden brass
                2 -> Color(0xFFE3E4E6) // Silver nickel-steel
                1 -> Color(0xFFEFEFEF) // Light silver
                else -> Color(0xFFEAEAEA)
            }
            Box(
                modifier = Modifier
                    .size(coinSize)
                    .background(coinColor, shape = RoundedCornerShape(50))
                    .border(2.dp, RetroOutline, shape = RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                // Inner circle groove
                Box(
                    modifier = Modifier
                        .size(coinSize - 10.dp)
                        .border(0.75.dp, RetroOutline.copy(alpha = 0.3f), shape = RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "₹$value",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        ),
                        color = RetroOutline
                    )
                }
            }
        }

        // Count badge positioned at top-right of coin
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp))
                .border(1.dp, RetroOutline, shape = RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = "x$count",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun TinyNoteView(value: Int, count: Int, modifier: Modifier = Modifier) {
    val noteColor = when (value) {
        500 -> Color(0xFFE5E0D8)
        200 -> Color(0xFFFBE4C4)
        100 -> Color(0xFFE5DBFF)
        50 -> Color(0xFFD0EBFF)
        20 -> Color(0xFFE2F9E1)
        10 -> Color(0xFFEDDFC6)
        else -> Color(0xFFF1F3F5)
    }
    Box(
        modifier = modifier
            .width(42.dp)
            .height(24.dp)
            .background(noteColor, shape = RoundedCornerShape(3.dp))
            .border(1.dp, RetroOutline, shape = RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "₹$value\nx$count",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 6.sp,
                lineHeight = 7.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            ),
            color = RetroOutline
        )
    }
}

@Composable
fun TinyCoinView(value: Int, count: Int, modifier: Modifier = Modifier) {
    val coinColor = when (value) {
        20 -> Color(0xFFF3C65F)
        10 -> Color(0xFFF3C65F)
        5 -> Color(0xFFEBD29B)
        2 -> Color(0xFFE3E4E6)
        1 -> Color(0xFFEFEFEF)
        else -> Color(0xFFEAEAEA)
    }
    Box(
        modifier = modifier
            .size(24.dp)
            .background(coinColor, shape = RoundedCornerShape(50))
            .border(1.dp, RetroOutline, shape = RoundedCornerShape(50)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "₹$value\nx$count",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 5.sp,
                lineHeight = 6.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            ),
            color = RetroOutline
        )
    }
}
