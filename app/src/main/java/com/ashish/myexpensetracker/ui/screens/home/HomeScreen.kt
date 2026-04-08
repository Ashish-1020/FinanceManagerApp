package com.ashish.myexpensetracker.ui.screens.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ashish.myexpensetracker.domain.model.Transaction
import com.ashish.myexpensetracker.ui.components.TransactionItem
import com.ashish.myexpensetracker.ui.components.creditScoreCard.CreditScorePremiumUI
import com.ashish.myexpensetracker.ui.components.currencychoser.CurrencyBottomSheet
import com.ashish.myexpensetracker.ui.components.currencychoser.CurrencySelectorCard
import com.ashish.myexpensetracker.ui.components.currencychoser.currencySymbol
import com.ashish.myexpensetracker.ui.components.topbar.PayUTopBar
import com.ashish.myexpensetracker.ui.theme.AccentCyan
import com.ashish.myexpensetracker.ui.theme.GradientEnd
import com.ashish.myexpensetracker.ui.theme.GradientStart
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddClick: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onNotificationClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMonthYearPicker by remember { mutableStateOf(false) }
    var deletedTransaction by remember { mutableStateOf<Transaction?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            PayUTopBar(
                title = "Home",
                subtitle = "Track your daily money",
                notificationCount = 2,
                onSearchClick = {},
                onNotificationClick = onNotificationClick
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(GradientStart, GradientEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Transaction", tint = Color.White)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                CreditScorePremiumUI(modifier = Modifier.padding(horizontal = 16.dp))
            }

            item {
                Spacer(Modifier.height(12.dp))
                uiState.selectedCurrency?.let { selectedCurrency ->
                    CurrencySelectorCard(
                        selectedCurrency = selectedCurrency,
                        onClick = { viewModel.openCurrencySheet() }
                    )
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { showMonthYearPicker = true }) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "Select month and year",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = "${selectedDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${selectedDate.year}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${uiState.transactions.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (uiState.isLoading) {
                item {
                    Text(
                        text = "Loading...",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (uiState.transactions.isEmpty()) {
                item { EmptyTransactions() }
            } else {
                items(uiState.transactions, key = { it.id }) { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        currencySymbol = uiState.selectedCurrency?.code?.let(::currencySymbol) ?: "₹",
                        onClick = { onTransactionClick(transaction.id) },
                        onDelete = {
                            deletedTransaction = transaction
                            viewModel.deleteTransaction(transaction)
                        }
                    )
                }
            }
        }
    }

    if (uiState.showCurrencySheet && uiState.selectedCurrency != null) {
        CurrencyBottomSheet(
            currencyList = uiState.currencyOptions,
            selectedCurrency = uiState.selectedCurrency!!,
            onSelect = { viewModel.selectCurrency(it) },
            onDismiss = { viewModel.closeCurrencySheet() }
        )
    }

    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            selectedDate = selectedDate,
            onDismissRequest = { showMonthYearPicker = false },
            onConfirm = { pickedMonth ->
                viewModel.setSelectedMonthYear(pickedMonth)
                showMonthYearPicker = false
            }
        )
    }

    LaunchedEffect(deletedTransaction) {
        deletedTransaction?.let {
            val result = snackbarHostState.showSnackbar(
                message = "Transaction deleted",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                // TODO: add undo behavior by inserting transaction again via use case.
            }
            deletedTransaction = null
        }
    }
}

@Composable
private fun EmptyTransactions() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "No transactions yet. Tap + to add one.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthYearPickerDialog(
    selectedDate: LocalDate,
    onDismissRequest: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val now = LocalDate.now()
    val monthNames = Month.entries.map {
        it.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }
    val years = (now.year - 15..now.year).toList().reversed()

    var selectedYear by remember(selectedDate) { mutableStateOf(selectedDate.year) }
    var selectedMonthIndex by remember(selectedDate) { mutableStateOf(selectedDate.monthValue - 1) }
    var monthExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Select Month") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = monthExpanded,
                    onExpandedChange = { monthExpanded = !monthExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = monthNames[selectedMonthIndex],
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Month") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = monthExpanded,
                        onDismissRequest = { monthExpanded = false }
                    ) {
                        monthNames.forEachIndexed { index, label ->
                            val isFutureMonth = selectedYear == now.year && (index + 1) > now.monthValue
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedMonthIndex = index
                                    monthExpanded = false
                                },
                                enabled = !isFutureMonth
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = yearExpanded,
                    onExpandedChange = { yearExpanded = !yearExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedYear.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Year") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = yearExpanded,
                        onDismissRequest = { yearExpanded = false }
                    ) {
                        years.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year.toString()) },
                                onClick = {
                                    selectedYear = year
                                    if (selectedYear == now.year && (selectedMonthIndex + 1) > now.monthValue) {
                                        selectedMonthIndex = now.monthValue - 1
                                    }
                                    yearExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(LocalDate.of(selectedYear, selectedMonthIndex + 1, 1))
                }
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
