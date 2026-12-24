package com.finpulse.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun categoryIcon(name: String): ImageVector = when (name) {
    "groceries" -> Icons.Rounded.ShoppingCart
    "transport" -> Icons.Rounded.DirectionsBus
    "home" -> Icons.Rounded.Home
    "cafe" -> Icons.Rounded.Restaurant
    "entertainment" -> Icons.Rounded.Movie
    "health" -> Icons.Rounded.Favorite
    "clothing" -> Icons.Rounded.Checkroom
    "communication" -> Icons.Rounded.PhoneAndroid
    "salary" -> Icons.Rounded.Work
    "freelance" -> Icons.Rounded.Laptop
    "gift" -> Icons.Rounded.CardGiftcard
    "income_other" -> Icons.Rounded.TrendingUp
    "cash" -> Icons.Rounded.Payments
    "card" -> Icons.Rounded.CreditCard
    "savings" -> Icons.Rounded.Savings
    "wallet" -> Icons.Rounded.AccountBalanceWallet
    else -> Icons.Rounded.Category
}

@Composable
fun CategoryIcon(
    iconName: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(color.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIcon(iconName),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(size * 0.55f),
        )
    }
}
