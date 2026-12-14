package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Adaptive Material 3 Card with a crisp coloured left border strip,
 * keeping one dedicated accent color per feature card.
 */
@Composable
fun AccentLeftBorderCard(
    accentColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    leftBorderWidth: Dp = 5.dp,
    elevation: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val cardModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .drawWithContent {
            drawContent()
            drawRect(
                color = accentColor,
                topLeft = Offset.Zero,
                size = Size(leftBorderWidth.toPx(), size.height)
            )
        }

    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val border = BorderStroke(1.dp, accentColor.copy(alpha = 0.24f))
    val cardElevation = CardDefaults.cardElevation(defaultElevation = elevation)

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = cardModifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = cardElevation
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
    } else {
        Card(
            modifier = cardModifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = cardElevation
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
    }
}
