package com.ashish.myexpensetracker.ui.screens.stats

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ashish.myexpensetracker.ui.components.creditScoreCard.BankHeroCard
import com.ashish.myexpensetracker.ui.components.graphs.ExpenseCategory
import com.ashish.myexpensetracker.ui.components.graphs.ExpenseLineChart
import com.ashish.myexpensetracker.ui.components.graphs.ExpensePoint
import com.ashish.myexpensetracker.ui.components.graphs.ExpensePieChart
import com.ashish.myexpensetracker.ui.components.graphs.ExpenseSavingsBarChart
import com.ashish.myexpensetracker.ui.components.graphs.ExpenseSavingsBarPoint
import com.ashish.myexpensetracker.ui.components.topbar.PayUTopBar
import com.ashish.myexpensetracker.domain.model.TransactionType
import com.ashish.myexpensetracker.ui.theme.*
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun StatsScreen(
    onNotificationClick: () -> Unit = {},
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    var selectedGraph by remember { mutableIntStateOf(0) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            PayUTopBar(
                title = "Statistics",
                subtitle = "Income, expense and savings",
                notificationCount = 2,
                onSearchClick = {},
                onNotificationClick = onNotificationClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {

        item {
            Spacer(Modifier.height(14.dp))
            BankHeroCard(
                userName = "Alex",
                bankName = "ADRBank",
                cardNumber = "8763 1111 2222 0329",
                cardHolderName = "ALEX",
                expiryDate = "10/28",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(18.dp))
        }

        item {
            // Month selector
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.changeMonth(-1) },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = null)
                }

                Text(
                    "${selectedDate.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${selectedDate.year}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                IconButton(
                    onClick = { viewModel.changeMonth(1) },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        item {
            StructuredSummarySection(
                currencySymbol = uiState.selectedCurrencySymbol,
                income = uiState.totalIncome,
                expense = uiState.totalExpense,
                savings = uiState.balance,
                savingsDelta = uiState.savingsDelta
            )
            Spacer(Modifier.height(18.dp))
        }

        val breakdown = uiState.incomeBreakdown

        item {
            Text(
                "Income Breakdown by Category",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        if (breakdown.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📊", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "No data for this period",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(breakdown) { item ->
                CategoryBreakdownRow(
                    breakdown = item,
                    currencySymbol = uiState.selectedCurrencySymbol
                )
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
            if (uiState.expenseBreakdown.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(
                        text = "Monthly Expense Graph",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))

                val chartData = uiState.expenseBreakdown.map {
                    ExpenseCategory(
                        name = it.category.label,
                        amount = it.total.toFloat(),
                        color = Color(it.category.colorHex)
                    )
                }

                ExpensePieChart(
                    categories = chartData,
                    currencySymbol = uiState.selectedCurrencySymbol,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )

                Spacer(Modifier.height(20.dp))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(
                    text = "Expense vs Savings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp)
            ) {
                listOf("Bar", "Line").forEachIndexed { index, label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selectedGraph == index) MaterialTheme.colorScheme.surface
                                else Color.Transparent
                            )
                            .noRippleClickable { selectedGraph = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selectedGraph == index) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            val monthlyExpensePoints = uiState.monthlyExpenseSavings.map {
                ExpensePoint(label = it.monthLabel, amount = it.expense.toFloat())
            }
            val weeklyExpensePoints = DayOfWeek.entries.map { day ->
                val weeklyTotal = uiState.transactions
                    .filter {
                        it.type == TransactionType.EXPENSE &&
                            it.date.dayOfWeek == day
                    }
                    .sumOf { it.amount }
                ExpensePoint(
                    label = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    amount = weeklyTotal.toFloat()
                )
            }

            if (selectedGraph == 0) {
                ExpenseSavingsBarChart(
                    points = uiState.monthlyExpenseSavings.map {
                        ExpenseSavingsBarPoint(
                            label = it.monthLabel,
                            expense = it.expense.toFloat(),
                            savings = it.savings.toFloat()
                        )
                    },
                    currencySymbol = uiState.selectedCurrencySymbol,
                    year = selectedDate.year,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )
            } else {
                ExpenseLineChart(
                    weeklyExpenses = weeklyExpensePoints,
                    monthlyExpenses = monthlyExpensePoints,
                    currencySymbol = uiState.selectedCurrencySymbol,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )
            }

            Spacer(Modifier.height(20.dp))
        }

        }
    }
}

@Composable
private fun StructuredSummarySection(
    currencySymbol: String,
    income: Double,
    expense: Double,
    savings: Double,
    savingsDelta: Double
) {
    val animatedSavings by animateFloatAsState(
        targetValue = savings.toFloat(),
        animationSpec = tween(700, easing = EaseOutCubic),
        label = "summary_savings"
    )
    val animatedIncome by animateFloatAsState(
        targetValue = income.toFloat(),
        animationSpec = tween(700, easing = EaseOutCubic),
        label = "summary_income"
    )
    val animatedExpense by animateFloatAsState(
        targetValue = expense.toFloat(),
        animationSpec = tween(700, easing = EaseOutCubic),
        label = "summary_expense"
    )

    val deltaText = if (savingsDelta >= 0) {
        "+$currencySymbol${"%.0f".format(savingsDelta)}"
    } else {
        "-$currencySymbol${"%.0f".format(kotlin.math.abs(savingsDelta))}"
    }
    val deltaColor = if (savingsDelta >= 0) Color(0xFF11998E) else Color(0xFFFF416C)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryMetricColumn(
                title = "Savings",
                value = "$currencySymbol${"%.0f".format(animatedSavings)}",
                subtitle = deltaText,
                subtitleColor = deltaColor,
                modifier = Modifier.weight(1f)
            )

            VerticalDivider(
                modifier = Modifier.height(42.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
            )

            SummaryMetricColumn(
                title = "Income",
                value = "$currencySymbol${"%.0f".format(animatedIncome)}",
                subtitle = "This month",
                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            VerticalDivider(
                modifier = Modifier.height(42.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
            )

            SummaryMetricColumn(
                title = "Expense",
                value = "$currencySymbol${"%.0f".format(animatedExpense)}",
                subtitle = "This month",
                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryMetricColumn(
    title: String,
    value: String,
    subtitle: String,
    subtitleColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = subtitleColor
        )
    }
}

@Composable
private fun CategoryBreakdownRow(
    breakdown: CategoryBreakdown,
    currencySymbol: String
) {
    val animatedWidth by animateFloatAsState(
        targetValue = breakdown.percentage / 100f,
        animationSpec = tween(700, easing = EaseOutCubic),
        label = "bar_width"
    )

    val categoryColor = Color(breakdown.category.colorHex)

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(breakdown.category.emoji)
            }

            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Row(
                    Modifier.fillMaxWidth(),
                    Arrangement.SpaceBetween
                ) {
                    Text(breakdown.category.label)
                    Text("$currencySymbol${"%.0f".format(breakdown.total)}")
                }

                Spacer(Modifier.height(4.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outline.copy(0.2f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(animatedWidth)
                            .fillMaxHeight()
                            .background(categoryColor)
                    )
                }

                Text("${"%.1f".format(breakdown.percentage)}%")
            }
        }
    }
}

// ✅ Clean reusable modifier
fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier =
    this.then(
        Modifier.clickable(
            indication = null,
            interactionSource = MutableInteractionSource()
        ) { onClick() }
    )