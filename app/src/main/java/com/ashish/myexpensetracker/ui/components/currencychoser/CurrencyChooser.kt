package com.ashish.myexpensetracker.ui.components.currencychoser

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun currencyCardGradient(isDark: Boolean): Brush {
    return if (isDark) {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.tertiaryContainer
            )
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}
@Composable
fun CurrencySelectorCard(
    selectedCurrency: Currency,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val onContainerPrimary = if (isDark) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val onContainerSecondary = onContainerPrimary.copy(alpha = 0.75f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {

        Row(
            modifier = Modifier
                .background(currencyCardGradient(isDark))
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),

            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(selectedCurrency.flagEmoji, fontSize = 28.sp)

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        selectedCurrency.code,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = onContainerPrimary
                    )
                    Text(
                        selectedCurrency.name,
                        fontSize = 14.sp,
                        color = onContainerSecondary
                    )
                }
            }

            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = onContainerPrimary
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyBottomSheet(
    currencyList: List<Currency>,
    selectedCurrency: Currency,
    onSelect: (Currency) -> Unit,
    onDismiss: () -> Unit
) {

    var search by remember { mutableStateOf("") }

    val filtered = currencyList.filter {
        it.code.contains(search, true) ||
                it.name.contains(search, true)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            // 🔍 Search Bar
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search currency") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn {

                items(filtered) { currency ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(currency)
                                onDismiss()
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(currency.flagEmoji, fontSize = 24.sp)

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(currency.code, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                currency.name,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }

                        if (currency.code == selectedCurrency.code) {
                            Text("✓", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CurrencyScreen() {

    val currencyList = listOf(
        Currency("CAD", "Canadian Dollar", "🇨🇦"),
        Currency("USD", "US Dollar", "🇺🇸"),
        Currency("INR", "Indian Rupee", "🇮🇳"),
        Currency("EUR", "Euro", "🇪🇺")
    )

    var selectedCurrency by remember { mutableStateOf(currencyList[0]) }
    var showSheet by remember { mutableStateOf(false) }

    // ✅ MAIN UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        CurrencySelectorCard(
            selectedCurrency = selectedCurrency,
            onClick = { showSheet = true }
        )
    }

    // ✅ IMPORTANT: PLACE HERE (ROOT LEVEL)
    if (showSheet) {
        CurrencyBottomSheet(
            currencyList = currencyList,
            selectedCurrency = selectedCurrency,
            onSelect = { selectedCurrency = it },
            onDismiss = { showSheet = false }
        )
    }
}


@Preview
@Composable
fun CurrencyScreenPreview() {
    CurrencyScreen()
}