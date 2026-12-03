package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.data.model.ExpenseCategory

@Composable
fun CategoryIcon(
    category: ExpenseCategory,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    val imageVector = when (category) {
        ExpenseCategory.FOOD -> Icons.Default.Restaurant
        ExpenseCategory.GROCERIES -> Icons.Default.ShoppingCart
        ExpenseCategory.CHAI_SNACKS -> Icons.Default.LocalCafe
        ExpenseCategory.TRAVEL -> Icons.Default.DirectionsCar
        ExpenseCategory.SHOPPING -> Icons.Default.ShoppingBag
        ExpenseCategory.BILLS -> Icons.Default.ElectricBolt
        ExpenseCategory.HEALTH -> Icons.Default.LocalHospital
        ExpenseCategory.ENTERTAINMENT -> Icons.Default.ConfirmationNumber
        ExpenseCategory.OTHERS -> Icons.Default.Category
    }

    Icon(
        imageVector = imageVector,
        contentDescription = category.displayName,
        modifier = modifier,
        tint = tint
    )
}
