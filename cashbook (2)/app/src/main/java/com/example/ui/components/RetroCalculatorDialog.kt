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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.RetroCoral
import com.example.ui.theme.RetroCreamBg
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.RetroYellow

@Composable
fun RetroCalculatorDialog(
    onDismissRequest: () -> Unit
) {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }
    var copiedToast by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val clipboardManager = LocalClipboardManager.current

    fun onNumberClick(num: String) {
        triggerPowerfulHaptic(haptic)
        playRetroClickSound()
        if (display == "0" || isNewNumber) {
            display = num
            isNewNumber = false
        } else {
            if (display.length < 12) {
                display += num
            }
        }
    }

    fun onDecimalClick() {
        triggerPowerfulHaptic(haptic)
        playRetroClickSound()
        if (isNewNumber) {
            display = "0."
            isNewNumber = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    fun onOperatorClick(op: String) {
        triggerPowerfulHaptic(haptic)
        playRetroClickSound()
        expression = "$display $op "
        isNewNumber = true
    }

    fun onClearClick() {
        triggerPowerfulHaptic(haptic)
        playRetroClickSound()
        display = "0"
        expression = ""
        isNewNumber = true
    }

    fun onBackspaceClick() {
        triggerPowerfulHaptic(haptic)
        playRetroClickSound()
        if (display.length > 1) {
            display = display.substring(0, display.length - 1)
        } else {
            display = "0"
            isNewNumber = true
        }
    }

    fun onEqualsClick() {
        triggerPowerfulHaptic(haptic)
        playRetroCoinSound()
        if (expression.isNotBlank()) {
            val parts = expression.trim().split(" ")
            if (parts.size >= 2) {
                val num1 = parts[0].toDoubleOrNull() ?: 0.0
                val op = parts[1]
                val num2 = display.toDoubleOrNull() ?: 0.0
                val result = when (op) {
                    "+" -> num1 + num2
                    "-" -> num1 - num2
                    "×", "*" -> num1 * num2
                    "÷", "/" -> if (num2 != 0.0) num1 / num2 else Double.NaN
                    else -> num2
                }
                expression = "$parts[0] $op $num2 ="
                if (result.isNaN()) {
                    display = "Error"
                } else {
                    // Format result cleanly
                    val formatted = if (result % 1.0 == 0.0) {
                        result.toLong().toString()
                    } else {
                        String.format("%.2f", result)
                    }
                    display = formatted
                }
                isNewNumber = true
            }
        }
    }

    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.5.dp, RetroOutline, shape = RoundedCornerShape(22.dp))
                .background(Color.White, shape = RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = null,
                        tint = RetroOutline,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "QUICK CALCULATOR",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        ),
                        color = RetroOutline
                    )
                }
                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.testTag("close_calculator_dialog")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = RetroOutline
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Display Screen (Retro Yellow Notepad style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RetroCreamBg, shape = RoundedCornerShape(14.dp))
                    .border(2.dp, RetroOutline, shape = RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = expression.ifBlank { " " },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = RetroOutline.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = display,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp
                        ),
                        color = RetroOutline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Calculator Keypad
            val buttons = listOf(
                listOf("C" to RetroCoral, "⌫" to RetroYellow, "÷" to RetroTeal, "×" to RetroTeal),
                listOf("7" to Color.White, "8" to Color.White, "9" to Color.White, "-" to RetroTeal),
                listOf("4" to Color.White, "5" to Color.White, "6" to Color.White, "+" to RetroTeal),
                listOf("1" to Color.White, "2" to Color.White, "3" to Color.White, "=" to RetroYellow),
                listOf("0" to Color.White, "." to Color.White)
            )

            buttons.forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { (label, bg) ->
                        val isEquals = label == "="
                        val isZero = label == "0" && rowIndex == 4
                        val weight = if (isEquals) 1f else if (isZero) 2f else 1f

                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .height(46.dp)
                                .background(bg, shape = RoundedCornerShape(10.dp))
                                .border(2.dp, RetroOutline, shape = RoundedCornerShape(10.dp))
                                .clickable {
                                    when (label) {
                                        "C" -> onClearClick()
                                        "⌫" -> onBackspaceClick()
                                        "÷", "×", "-", "+" -> onOperatorClick(label)
                                        "=" -> onEqualsClick()
                                        "." -> onDecimalClick()
                                        else -> onNumberClick(label)
                                    }
                                }
                                .testTag("calc_btn_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (label.length > 1) 14.sp else 18.sp
                                ),
                                color = if (bg == RetroCoral || bg == RetroTeal) Color.White else RetroOutline
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Copy Result Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(RetroYellow, shape = RoundedCornerShape(12.dp))
                    .border(2.dp, RetroOutline, shape = RoundedCornerShape(12.dp))
                    .clickable {
                        triggerPowerfulHaptic(haptic)
                        playRetroClickSound()
                        clipboardManager.setText(AnnotatedString(display))
                        copiedToast = true
                    }
                    .testTag("calc_copy_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = RetroOutline,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copiedToast) "COPIED TO CLIPBOARD! ✓" else "COPY RESULT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        ),
                        color = RetroOutline
                    )
                }
            }
        }
    }
}
