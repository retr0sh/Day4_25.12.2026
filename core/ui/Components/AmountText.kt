package com.finpulse.core.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.finpulse.core.model.Currency
import com.finpulse.core.model.MoneyFormatter

@Composable
fun AmountText(
    amountMinor: Long,
    currency: Currency,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = Color.Unspecified,
    withSign: Boolean = false,
) {
    Text(
        text = MoneyFormatter.format(amountMinor, currency, withSign),
        modifier = modifier,
        style = style,
        color = color,
        maxLines = 1,
    )
}
