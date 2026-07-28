package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.RetroCoral
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.RetroYellow

@Composable
fun AddDebtDialog(
    initialType: String = "LENT",
    onDismissRequest: () -> Unit,
    onSaveDebt: (personName: String, amount: Double, type: String, note: String, dueDate: String) -> Unit
) {
    var personName by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(initialType) } // "LENT" (Owed to me) or "BORROWED" (I owe)
    var note by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val haptic = LocalHapticFeedback.current

    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.5.dp, RetroOutline, shape = RoundedCornerShape(20.dp))
                .background(Color.White, shape = RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Handshake,
                        contentDescription = null,
                        tint = RetroOutline,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NEW DEBT RECORD",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        ),
                        color = RetroOutline
                    )
                }
                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.testTag("close_add_debt_dialog")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = RetroOutline
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Type Selector: "LENT" vs "BORROWED"
            Text(
                text = "DEBT TYPE:",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                ),
                color = RetroOutline
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LENT Option (Owed to me)
                val isLent = type == "LENT"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(
                            color = if (isLent) RetroTeal else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = 2.dp,
                            color = if (isLent) RetroOutline else RetroOutline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            triggerPowerfulHaptic(haptic)
                            type = "LENT"
                        }
                        .testTag("debt_type_lent"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OWED TO ME (LENT)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = if (isLent) Color.White else RetroOutline
                        )
                    )
                }

                // BORROWED Option (I owe)
                val isBorrowed = type == "BORROWED"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(
                            color = if (isBorrowed) RetroCoral else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = 2.dp,
                            color = if (isBorrowed) RetroOutline else RetroOutline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            triggerPowerfulHaptic(haptic)
                            type = "BORROWED"
                        }
                        .testTag("debt_type_borrowed"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "I OWE (BORROWED)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = if (isBorrowed) Color.White else RetroOutline
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Person Name Field
            Text(
                text = if (type == "LENT") "PERSON WHO OWES YOU:" else "PERSON YOU OWE:",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                ),
                color = RetroOutline
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = personName,
                onValueChange = {
                    personName = it
                    if (errorMessage.isNotBlank()) errorMessage = ""
                },
                placeholder = { Text("e.g., Alex, Roommate, Shopkeeper", color = RetroOutline.copy(alpha = 0.4f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_debt_person"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RetroOutline,
                    unfocusedBorderColor = RetroOutline.copy(alpha = 0.5f),
                    focusedLabelColor = RetroOutline
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Amount Field
            Text(
                text = "AMOUNT (₹):",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                ),
                color = RetroOutline
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = amountStr,
                onValueChange = {
                    if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        amountStr = it
                        if (errorMessage.isNotBlank()) errorMessage = ""
                    }
                },
                placeholder = { Text("0.00", color = RetroOutline.copy(alpha = 0.4f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_debt_amount"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RetroOutline,
                    unfocusedBorderColor = RetroOutline.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Note Field
            Text(
                text = "REASON / NOTE (OPTIONAL):",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                ),
                color = RetroOutline
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("e.g., Dinner bill, Taxi share, Fuel", color = RetroOutline.copy(alpha = 0.4f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_debt_note"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RetroOutline,
                    unfocusedBorderColor = RetroOutline.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Due Date Field
            Text(
                text = "DUE DATE (OPTIONAL):",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                ),
                color = RetroOutline
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = dueDate,
                onValueChange = { dueDate = it },
                placeholder = { Text("e.g., Next Friday, 15 Aug", color = RetroOutline.copy(alpha = 0.4f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_debt_duedate"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RetroOutline,
                    unfocusedBorderColor = RetroOutline.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            if (errorMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = RetroCoral
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(RetroYellow, shape = RoundedCornerShape(12.dp))
                    .border(2.dp, RetroOutline, shape = RoundedCornerShape(12.dp))
                    .clickable {
                        triggerPowerfulHaptic(haptic)
                        playRetroCoinSound()
                        val amt = amountStr.toDoubleOrNull() ?: 0.0
                        if (personName.isBlank()) {
                            errorMessage = "Please enter the person's name!"
                        } else if (amt <= 0.0) {
                            errorMessage = "Please enter a valid amount greater than 0!"
                        } else {
                            onSaveDebt(personName.trim(), amt, type, note.trim(), dueDate.trim())
                            onDismissRequest()
                        }
                    }
                    .testTag("save_debt_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SAVE DEBT RECORD",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    ),
                    color = RetroOutline,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
