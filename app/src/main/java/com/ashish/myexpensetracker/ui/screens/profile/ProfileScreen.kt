package com.ashish.myexpensetracker.ui.screens.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ashish.myexpensetracker.ui.components.currencychoser.currencyDisplayName
import com.ashish.myexpensetracker.ui.components.topbar.PayUTopBar
import com.ashish.myexpensetracker.ui.theme.*

@Composable
fun ProfileScreen(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onNotificationClick: () -> Unit = {},
    onProfileDetailsClick: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            PayUTopBar(
                title = "Profile",
                subtitle = "Preferences and account",
                notificationCount = 2,
                onSearchClick = {},
                onNotificationClick = onNotificationClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
        Spacer(Modifier.height(20.dp))

        // Avatar + name
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(GradientStart, GradientEnd))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("💼", fontSize = 36.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Finance Tracker",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Personal Finance Manager",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(28.dp))

        FinancialSnapshotSection(
            totalTransactions = uiState.totalTransactions,
            thisMonthTransactions = uiState.thisMonthTransactions,
            totalIncome = uiState.totalIncome,
            totalExpense = uiState.totalExpense,
            currencySymbol = uiState.selectedCurrencySymbol
        )

        Spacer(Modifier.height(28.dp))

        // Settings section
        Text(
            "Settings",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column {
                SettingRow(
                    icon = Icons.Filled.Person,
                    title = "Profile Details",
                    subtitle = "View your account information",
                    action = { Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    onClick = onProfileDetailsClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingRow(
                    icon = if (isDarkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                    title = if (isDarkMode) "Dark Mode" else "Light Mode",
                    subtitle = "Toggle app appearance",
                    action = {
                        AnimatedThemeToggle(
                            checked = isDarkMode,
                            onToggle = onToggleTheme
                        )
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingRow(
                    icon = Icons.Filled.Language,
                    title = "Currency",
                    subtitle = "${currencyDisplayName(uiState.selectedCurrencyCode)} (${uiState.selectedCurrencySymbol} ${uiState.selectedCurrencyCode})",
                    action = { Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingRow(
                    icon = Icons.Filled.Notifications,
                    title = "Notifications",
                    subtitle = "Spending alerts & reminders",
                    action = { Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    onClick = onNotificationClick
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // About
        Text(
            "About",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column {
                SettingRow(
                    icon = Icons.Filled.Info,
                    title = "Version",
                    subtitle = "1.0.0 (Build 1)",
                    action = {}
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingRow(
                    icon = Icons.Filled.Code,
                    title = "Tech Stack",
                    subtitle = "MVVM · Clean Arch · Hilt · Room · Compose",
                    action = {}
                )
            }
        }
        }
    }
}

@Composable
private fun FinancialSnapshotSection(
    totalTransactions: Int,
    thisMonthTransactions: Int,
    totalIncome: Double,
    totalExpense: Double,
    currencySymbol: String
) {
    val net = totalIncome - totalExpense
    val safeIncome = if (totalIncome <= 0.0) 1.0 else totalIncome
    val spendRatio = (totalExpense / safeIncome).coerceIn(0.0, 1.0)
    val netColor = if (net >= 0) Color(0xFF3DCC8E) else Color(0xFFFF6B6B)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Financial Snapshot",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = "$thisMonthTransactions this month",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    modifier = Modifier.weight(1f),
                    label = "Income",
                    value = "$currencySymbol${"%.0f".format(totalIncome)}",
                    valueColor = Color(0xFF3DCC8E),
                    icon = Icons.Filled.TrendingUp
                )
                MetricTile(
                    modifier = Modifier.weight(1f),
                    label = "Expense",
                    value = "$currencySymbol${"%.0f".format(totalExpense)}",
                    valueColor = Color(0xFFFF6B6B),
                    icon = Icons.Filled.TrendingDown
                )
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Net Balance",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (net >= 0) {
                                "+$currencySymbol${"%.0f".format(net)}"
                            } else {
                                "-$currencySymbol${"%.0f".format(kotlin.math.abs(net))}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = netColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "$totalTransactions total txns",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Spending Ratio",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { spendRatio.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (spendRatio < 0.7f) Color(0xFF3DCC8E) else Color(0xFFFF9E3D),
                trackColor = MaterialTheme.colorScheme.surface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${(spendRatio * 100).toInt()}% of income spent",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricTile(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color,
    icon: ImageVector
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = valueColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    action: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Row(
        Modifier
            .fillMaxWidth()
            .then(rowModifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        action()
    }
}

@Composable
private fun AnimatedThemeToggle(
    checked: Boolean,
    onToggle: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "theme_toggle_progress"
    )

    val knobOffsetX by animateDpAsState(
        targetValue = if (checked) 43.dp else 1.dp,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "theme_toggle_knob_offset"
    )

    val knobSize by animateDpAsState(
        targetValue = if (checked) 23.dp else 26.dp,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "theme_toggle_knob_size"
    )

    val borderColor = lerp(Color(0xFF5B7EA1), Color(0xFF3A3D43), progress)

    Box(
        modifier = Modifier
            .width(72.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        lerp(Color(0xFF5E89B0), Color(0xFF2B2D31), progress),
                        lerp(Color(0xFF4E7AA3), Color(0xFF46484E), progress)
                    )
                )
            )
            .border(1.2.dp, borderColor, RoundedCornerShape(999.dp))
            .clickable { onToggle() }
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        // Stars become visible in dark mode.
        listOf(
            Triple(10.dp, 6.dp, 7.sp),
            Triple(20.dp, 16.dp, 8.sp),
            Triple(32.dp, 8.dp, 6.sp)
        ).forEach { (x, y, size) ->
            Text(
                text = "✦",
                color = Color.White.copy(alpha = progress),
                fontSize = size,
                modifier = Modifier.offset(x = x, y = y)
            )
        }

        // Clouds visible in light mode.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 3.dp, bottom = 3.dp)
                .size(width = 28.dp, height = 11.dp)
        ) {
            val cloudAlpha = 0.85f * (1f - progress)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = cloudAlpha))
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = 2.dp, y = (-2).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = cloudAlpha))
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .align(Alignment.BottomCenter)
                    .offset(y = (-4).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = cloudAlpha))
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-2).dp, y = (-2).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = cloudAlpha))
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = knobOffsetX)
                .size(knobSize)
                .clip(CircleShape)
                .background(lerp(Color(0xFFF2C14E), Color(0xFFB8C1CC), progress))
                .border(
                    width = 1.2.dp,
                    color = lerp(Color(0xFFFFF6D5), Color(0xFFDCE2E8), progress),
                    shape = CircleShape
                )
        ) {
            if (checked) {
                Box(
                    Modifier
                        .size(5.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = 4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF8D9AAE))
                )
                Box(
                    Modifier
                        .size(4.dp)
                        .align(Alignment.CenterStart)
                        .offset(x = 3.dp, y = 2.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF8D9AAE))
                )
                Box(
                    Modifier
                        .size(4.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF8D9AAE))
                )
            }
        }
    }
}
