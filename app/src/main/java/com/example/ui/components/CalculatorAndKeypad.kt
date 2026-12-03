package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentMethod
import com.example.ui.theme.CashBrandColor
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.UpiBrandColor
import com.example.util.CurrencyFormatter

@Composable
fun CalculatorDisplaySection(
    expression: String,
    evaluatedAmount: Double,
    selectedPaymentMethod: PaymentMethod,
    onPaymentMethodChange: (PaymentMethod) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    onAddQuickAmount: (Double) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNoteInput by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Mode Selector: UPI vs Cash
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Payment Method Toggle Bar
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    PaymentTogglePill(
                        label = "UPI / Online",
                        icon = Icons.Default.PhoneAndroid,
                        isSelected = selectedPaymentMethod == PaymentMethod.UPI,
                        brandColor = UpiBrandColor,
                        onClick = { onPaymentMethodChange(PaymentMethod.UPI) },
                        testTag = "toggle_upi_button"
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    PaymentTogglePill(
                        label = "Cash",
                        icon = Icons.Default.Payments,
                        isSelected = selectedPaymentMethod == PaymentMethod.CASH,
                        brandColor = CashBrandColor,
                        onClick = { onPaymentMethodChange(PaymentMethod.CASH) },
                        testTag = "toggle_cash_button"
                    )
                }

                // Note icon toggle or Clear button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showNoteInput = !showNoteInput },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Add Note",
                            tint = if (note.isNotEmpty() || showNoteInput) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (expression.isNotEmpty()) {
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("calculator_clear_top_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Big Amount Display with Calculator Expression
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calculator_amount_display"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (expression.isEmpty()) "₹0" else "₹$expression",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = if (expression.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else CoralExpense,
                    maxLines = 1
                )

                // If expression has operations (e.g. +), show evaluated result
                if (expression.contains("+") || expression.contains("-")) {
                    Text(
                        text = "= ${CurrencyFormatter.format(evaluatedAmount)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            // Quick Preset Chips (+20, +50, +100, +200, +500)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(20.0, 50.0, 100.0, 200.0, 500.0).forEach { amount ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onAddQuickAmount(amount) }
                            .padding(vertical = 6.dp)
                            .testTag("quick_chip_${amount.toInt()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+₹${amount.toInt()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Optional Note Field
            AnimatedVisibility(visible = showNoteInput || note.isNotEmpty()) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = onNoteChange,
                        placeholder = { Text("Note (e.g. dinner with friends, chai)", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expense_note_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    brandColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val view = LocalView.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) brandColor else Color.Transparent)
            .clickable {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FastCalculatorKeypad(
    onDigitClick: (String) -> Unit,
    onOperatorClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current

    val hapticDigit = { digit: String ->
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onDigitClick(digit)
    }

    val hapticOp = { op: String ->
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onOperatorClick(op)
    }

    val hapticBs = {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onBackspace()
    }

    val hapticClear = {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onClear()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: 7, 8, 9, ⌫
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(text = "7", onClick = { hapticDigit("7") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "8", onClick = { hapticDigit("8") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "9", onClick = { hapticDigit("9") }, modifier = Modifier.weight(1f))
            KeypadIconButton(
                icon = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Backspace",
                onClick = hapticBs,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                iconTint = CoralExpense,
                modifier = Modifier.weight(1f),
                testTag = "keypad_btn_backspace"
            )
        }

        // Row 2: 4, 5, 6, +
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(text = "4", onClick = { hapticDigit("4") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "5", onClick = { hapticDigit("5") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "6", onClick = { hapticDigit("6") }, modifier = Modifier.weight(1f))
            KeypadButton(
                text = "+",
                onClick = { hapticOp("+") },
                textColor = EmeraldPrimary,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f),
                testTag = "keypad_btn_plus"
            )
        }

        // Row 3: 1, 2, 3, C
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(text = "1", onClick = { hapticDigit("1") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "2", onClick = { hapticDigit("2") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "3", onClick = { hapticDigit("3") }, modifier = Modifier.weight(1f))
            KeypadButton(
                text = "C",
                onClick = hapticClear,
                textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f),
                testTag = "keypad_btn_clear"
            )
        }

        // Row 4: 0, 00, .
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(text = "0", onClick = { hapticDigit("0") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "00", onClick = { hapticDigit("00") }, modifier = Modifier.weight(1f))
            KeypadButton(text = ".", onClick = { hapticDigit(".") }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun KeypadButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    testTag: String = "keypad_btn_$text"
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun KeypadIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}
