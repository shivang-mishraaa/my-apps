package com.example.ui.components

import android.view.HapticFeedbackConstants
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExpenseCategory
import com.example.ui.theme.CoralExpense
import com.example.util.CurrencyFormatter

@Composable
fun CategoryOneTapGrid(
    selectedCategory: ExpenseCategory?,
    pendingAmount: Double,
    onCategoryTap: (ExpenseCategory) -> Unit,
    onPrimaryLogClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val categories = ExpenseCategory.values()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "1-TAP LOG TO CATEGORY",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (pendingAmount > 0) {
                Text(
                    text = "Tap any category to log instantly",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoralExpense,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3x3 Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.toList().chunked(3).forEach { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowCategories.forEach { category ->
                        val isSelected = selectedCategory == category
                        CategoryTile(
                            category = category,
                            isSelected = isSelected,
                            pendingAmount = pendingAmount,
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                onCategoryTap(category)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Primary Action Button (Subtract & Log)
        if (pendingAmount > 0) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    onPrimaryLogClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("primary_subtract_log_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralExpense,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Subtract & Log ${CurrencyFormatter.format(pendingAmount)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: ExpenseCategory,
    isSelected: Boolean,
    pendingAmount: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = category.color
    val activeBorderColor = if (isSelected) categoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val activeBgColor = if (isSelected) categoryColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(activeBgColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = activeBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("category_tile_${category.id}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                CategoryIcon(
                    category = category,
                    modifier = Modifier.size(20.dp),
                    tint = categoryColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = category.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = if (isSelected) categoryColor else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
