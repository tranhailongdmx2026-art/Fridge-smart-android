package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.LunchDining
import androidx.compose.material.icons.outlined.SetMeal
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExpiryStatus
import com.example.data.FoodCategory
import com.example.data.InventoryFilter
import com.example.ui.theme.CatCookedBg
import com.example.ui.theme.CatCookedTint
import com.example.ui.theme.CatDairyBg
import com.example.ui.theme.CatDairyTint
import com.example.ui.theme.CatEggBg
import com.example.ui.theme.CatEggTint
import com.example.ui.theme.CatMeatBg
import com.example.ui.theme.CatMeatTint
import com.example.ui.theme.CatOtherBg
import com.example.ui.theme.CatOtherTint
import com.example.ui.theme.CatProduceBg
import com.example.ui.theme.CatProduceTint
import com.example.ui.theme.LocalFridgeColors

@Composable
fun HeroHeaderWithStats(
    totalCount: Int,
    priorityCount: Int,
    expiredCount: Int,
    activeFilter: InventoryFilter,
    isOnInventoryTab: Boolean,
    onStatClick: (InventoryFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalFridgeColors.current

    Box(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 42.dp)
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.linearGradient(listOf(extended.heroStart, extended.heroEnd))
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_fridge_hero_1797234440769),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    alpha = 0.88f,
                    modifier = Modifier.matchParentSize()
                )
                // Subtle dark scrim on left for guaranteed white text readability
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    extended.heroStart.copy(alpha = 0.82f),
                                    extended.heroStart.copy(alpha = 0.30f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 46.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Kitchen,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.app_title_header),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = stringResource(R.string.app_subtitle_header),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.90f),
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        // Overlapping 3-column summary stat cards aligned to bottom edge with crisp spacing
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                value = totalCount,
                label = stringResource(R.string.stat_total_label),
                accentColor = MaterialTheme.colorScheme.primary,
                isSelected = isOnInventoryTab && activeFilter == InventoryFilter.ALL,
                onClick = { onStatClick(InventoryFilter.ALL) },
                testTag = "stat_total_card",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                value = priorityCount,
                label = stringResource(R.string.stat_priority_label),
                accentColor = if (priorityCount > 0) extended.soonFg else MaterialTheme.colorScheme.primary,
                isSelected = isOnInventoryTab && activeFilter == InventoryFilter.SOON,
                onClick = { onStatClick(InventoryFilter.SOON) },
                testTag = "stat_priority_card",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                value = expiredCount,
                label = stringResource(R.string.stat_expired_label),
                accentColor = if (expiredCount > 0) extended.lateFg else MaterialTheme.colorScheme.primary,
                isSelected = isOnInventoryTab && activeFilter == InventoryFilter.LATE,
                onClick = { onStatClick(InventoryFilter.LATE) },
                testTag = "stat_expired_card",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatTile(
    value: Int,
    label: String,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val extended = LocalFridgeColors.current
    val borderColor = if (isSelected) accentColor else extended.cardBorder
    val borderWidth = if (isSelected) 1.5.dp else 1.dp

    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isSelected) 2.dp else 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun StatusPill(
    status: ExpiryStatus,
    modifier: Modifier = Modifier
) {
    val extended = LocalFridgeColors.current
    val (bg, fg, labelRes) = when (status) {
        ExpiryStatus.OK -> Triple(extended.okBg, extended.okFg, R.string.status_ok)
        ExpiryStatus.SOON -> Triple(extended.soonBg, extended.soonFg, R.string.status_soon)
        ExpiryStatus.LATE -> Triple(extended.lateBg, extended.lateFg, R.string.status_late)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

fun categoryIcon(category: FoodCategory): ImageVector = when (category) {
    FoodCategory.PRODUCE -> Icons.Rounded.Eco
    FoodCategory.MEAT_FISH -> Icons.Outlined.SetMeal
    FoodCategory.DAIRY -> Icons.Outlined.LocalDrink
    FoodCategory.EGGS -> Icons.Outlined.Egg
    FoodCategory.COOKED -> Icons.Outlined.LunchDining
    FoodCategory.OTHER -> Icons.Outlined.Inventory2
}

fun categoryColors(category: FoodCategory, isDark: Boolean): Pair<Color, Color> {
    return if (isDark) {
        when (category) {
            FoodCategory.PRODUCE -> Color(0xFF173827) to Color(0xFF7BE3A9)
            FoodCategory.MEAT_FISH -> Color(0xFF3E1F1D) to Color(0xFFFF9B93)
            FoodCategory.DAIRY -> Color(0xFF123346) to Color(0xFF7ED0F0)
            FoodCategory.EGGS -> Color(0xFF3B2D12) to Color(0xFFFFCF75)
            FoodCategory.COOKED -> Color(0xFF2B2242) to Color(0xFFCBB5FF)
            FoodCategory.OTHER -> Color(0xFF1F323B) to Color(0xFFA9C3CF)
        }
    } else {
        when (category) {
            FoodCategory.PRODUCE -> CatProduceBg to CatProduceTint
            FoodCategory.MEAT_FISH -> CatMeatBg to CatMeatTint
            FoodCategory.DAIRY -> CatDairyBg to CatDairyTint
            FoodCategory.EGGS -> CatEggBg to CatEggTint
            FoodCategory.COOKED -> CatCookedBg to CatCookedTint
            FoodCategory.OTHER -> CatOtherBg to CatOtherTint
        }
    }
}

@Composable
fun CategoryBadge(
    categoryName: String,
    modifier: Modifier = Modifier
) {
    val extended = LocalFridgeColors.current
    val category = FoodCategory.fromDisplayName(categoryName)
    val (bg, fg) = categoryColors(category, extended.isDark)

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = categoryIcon(category),
            contentDescription = category.displayName,
            tint = fg,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun NoticeBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    val extended = LocalFridgeColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = extended.noticeBg,
        border = BorderStroke(1.dp, extended.cardBorder.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String = stringResource(R.string.dialog_cancel),
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("dialog_confirm_button")
            ) {
                Text(
                    text = confirmText,
                    color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_dismiss_button")
            ) {
                Text(text = dismissText)
            }
        }
    )
}
