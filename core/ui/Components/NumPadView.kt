package com.finpulse.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NumPadView(
    amount: String,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowDecimal: Boolean = true,
    maxIntegerDigits: Int = 9,
    doneLabel: String? = null,
    doneEnabled: Boolean = true,
    onDone: () -> Unit = {},
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(if (allowDecimal) "," else "", "0", "⌫"),
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).height(54.dp))
                    } else {
                        FilledTonalButton(
                            onClick = {
                                if (key == "⌫") {
                                    onAmountChange(amount.dropLast(1))
                                } else {
                                    onAmountChange(appendNumPadKey(amount, key, maxIntegerDigits))
                                }
                            },
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        ) {
                            if (key == "⌫") {
                                Icon(
                                    imageVector = Icons.Rounded.Backspace,
                                    contentDescription = "Стереть",
                                    modifier = Modifier.size(22.dp),
                                )
                            } else {
                                Text(text = key, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }
        }
        if (doneLabel != null) {
            Button(
                onClick = onDone,
                enabled = doneEnabled,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(text = doneLabel, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

internal fun appendNumPadKey(current: String, key: String, maxIntegerDigits: Int = 9): String {
    if (key == ",") {
        if (current.contains(',')) return current
        return if (current.isEmpty()) "0," else "$current,"
    }
    val separatorIndex = current.indexOf(',')
    if (separatorIndex >= 0) {
        val decimals = current.substring(separatorIndex + 1)
        if (decimals.length >= 2) return current
        return current + key
    }
    if (current == "0") return key
    if (current.length >= maxIntegerDigits) return current
    return current + key
}
