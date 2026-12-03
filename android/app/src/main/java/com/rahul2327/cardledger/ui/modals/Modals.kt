package com.rahul2327.cardledger.ui.modals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahul2327.cardledger.domain.FinanceEngine
import com.rahul2327.cardledger.model.AppSettings
import com.rahul2327.cardledger.model.BankAccount
import com.rahul2327.cardledger.model.BankAccountInput
import com.rahul2327.cardledger.model.CardColorToken
import com.rahul2327.cardledger.model.CardInput
import com.rahul2327.cardledger.model.CardSummary
import com.rahul2327.cardledger.model.CashbackDestination
import com.rahul2327.cardledger.model.CreditCard
import com.rahul2327.cardledger.model.CurrencyCode
import com.rahul2327.cardledger.model.RecurringInput
import com.rahul2327.cardledger.model.RecurringItem
import com.rahul2327.cardledger.model.RecurringKind
import com.rahul2327.cardledger.model.SpendingCategory
import com.rahul2327.cardledger.model.Transaction
import com.rahul2327.cardledger.model.TransactionInput
import com.rahul2327.cardledger.model.TransactionModalPreset
import com.rahul2327.cardledger.model.TransactionType
import com.rahul2327.cardledger.ui.components.CircleIconButton
import com.rahul2327.cardledger.ui.theme.LocalCardLedgerColors
import com.rahul2327.cardledger.ui.theme.MonoFontFamily
import com.rahul2327.cardledger.ui.theme.chartColor
import com.rahul2327.cardledger.ui.theme.swatchColor
import java.util.Calendar
import java.util.TimeZone

private fun formatInputNumber(value: Double): String {
    val rounded = FinanceEngine.roundMoney(value)
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
}

private fun dateStringToUtcMillis(dateStr: String): Long {
    val p = FinanceEngine.parseDateParts(dateStr)
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(Calendar.YEAR, p.year)
        set(Calendar.MONTH, p.month - 1)
        set(Calendar.DAY_OF_MONTH, p.day)
    }.timeInMillis
}

private fun utcMillisToDateString(millis: Long): String {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = millis
    }
    return FinanceEngine.formatDateParts(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LedgerDatePickerDialog(
    initialDate: String,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit,
) {
    val initialMillis = remember(initialDate) { dateStringToUtcMillis(initialDate) }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        initialDisplayedMonthMillis = initialMillis,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val chosen = pickerState.selectedDateMillis
                    if (chosen != null) {
                        onDateSelected(utcMillisToDateString(chosen))
                    } else {
                        onDismiss()
                    }
                },
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormSheet(
    editingTx: Transaction?,
    preset: TransactionModalPreset?,
    settings: AppSettings,
    cards: List<CreditCard>,
    cardSummaries: List<CardSummary>,
    todayDate: String,
    onDismiss: () -> Unit,
    onSave: (TransactionInput) -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val currency = settings.currency
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialType = editingTx?.type
        ?: preset?.type
        ?: if (cards.isEmpty() && settings.bankAccounts.isNotEmpty()) {
            TransactionType.BANK_SPEND
        } else {
            TransactionType.SPEND
        }

    var txType by remember { mutableStateOf(initialType) }
    var selectedCardId by remember {
        mutableStateOf(
            editingTx?.cardId?.takeIf { id -> cards.any { it.id == id } }
                ?: preset?.cardId?.takeIf { id -> cards.any { it.id == id } }
                ?: cards.firstOrNull()?.id
                ?: "",
        )
    }
    var selectedBankId by remember {
        mutableStateOf(
            editingTx?.bankAccountId?.takeIf { id -> settings.bankAccounts.any { it.id == id } }
                ?: preset?.bankAccountId?.takeIf { id -> settings.bankAccounts.any { it.id == id } }
                ?: settings.bankAccounts.firstOrNull()?.id
                ?: "",
        )
    }
    var amountText by remember {
        mutableStateOf(
            editingTx?.amount?.let { formatInputNumber(it) }
                ?: preset?.amount?.takeIf { it > 0.0 }?.let { formatInputNumber(it) }
                ?: "",
        )
    }
    var description by remember {
        mutableStateOf(editingTx?.description ?: preset?.description ?: "")
    }
    var dateStr by remember { mutableStateOf(editingTx?.date ?: todayDate) }
    var category by remember {
        mutableStateOf<SpendingCategory?>(editingTx?.category)
    }
    var categoryManuallyPicked by remember { mutableStateOf(editingTx?.category != null) }
    var deductFromBank by remember {
        mutableStateOf(
            when {
                editingTx != null -> editingTx.deductFromBank ?: (editingTx.type == TransactionType.BANK_SPEND || editingTx.type == TransactionType.BANK_CREDIT)
                initialType == TransactionType.BANK_SPEND || initialType == TransactionType.BANK_CREDIT -> true
                initialType == TransactionType.PAYMENT -> settings.bankAccounts.isNotEmpty()
                else -> true
            },
        )
    }
    var cashbackDest by remember {
        mutableStateOf(
            editingTx?.cashbackDestination
                ?: preset?.cashbackDestination
                ?: CashbackDestination.STATEMENT,
        )
    }
    var selectedCycleKey by remember {
        mutableStateOf(editingTx?.statementCycleKey ?: preset?.statementCycleKey ?: "")
    }
    var paidByOther by remember { mutableStateOf(editingTx?.paidByOther == true) }
    var otherPersonName by remember { mutableStateOf(editingTx?.otherPersonName ?: "") }
    var reimbursed by remember { mutableStateOf(editingTx?.reimbursed == true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    var cardMenuOpen by remember { mutableStateOf(false) }
    var bankMenuOpen by remember { mutableStateOf(false) }
    var cycleMenuOpen by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedCard = cards.firstOrNull { it.id == selectedCardId }
    val selectedCardSummary = cardSummaries.firstOrNull { it.card.id == selectedCardId }
    val selectedBank = settings.bankAccounts.firstOrNull { it.id == selectedBankId }
        ?: settings.bankAccounts.firstOrNull()

    val effectiveCategory = category ?: FinanceEngine.inferSpendingCategory(description)

    val parsedAmount = amountText.trim().replace(",", "").toDoubleOrNull()
    val validAmount = parsedAmount != null && parsedAmount > 0.0 && parsedAmount <= FinanceEngine.MAX_AMOUNT

    // Projected bank balance preview
    val projectedBankPreview: Pair<String, Double>? = remember(
        txType, deductFromBank, cashbackDest, selectedBank, parsedAmount, editingTx,
    ) {
        if (selectedBank == null || parsedAmount == null || parsedAmount <= 0.0) return@remember null
        val bankEffectDelta = when (txType) {
            TransactionType.PAYMENT -> if (deductFromBank) -parsedAmount else null
            TransactionType.BANK_SPEND -> if (deductFromBank) -parsedAmount else null
            TransactionType.BANK_CREDIT -> if (deductFromBank) parsedAmount else null
            TransactionType.CASHBACK -> if (cashbackDest == CashbackDestination.BANK) parsedAmount else null
            TransactionType.SPEND -> null
        } ?: return@remember null

        val prevDelta = editingTx?.let {
            val eff = FinanceEngine.getTransactionBankEffect(it, settings.bankAccounts)
            if (eff?.account?.id == selectedBank.id) eff.delta else 0.0
        } ?: 0.0

        val projected = FinanceEngine.roundMoney(selectedBank.balance - prevDelta + bankEffectDelta)
        selectedBank.name to projected
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.surfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (editingTx != null) "Edit Entry" else "New Entry",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )

            // 2x2 Transaction Type Switcher
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TypeChipButton(
                        label = "Card Spend",
                        icon = Icons.Rounded.CreditCard,
                        selected = txType == TransactionType.SPEND,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            txType = TransactionType.SPEND
                            errorText = null
                        },
                    )
                    TypeChipButton(
                        label = "Bank / UPI",
                        icon = Icons.Rounded.AccountBalance,
                        selected = txType == TransactionType.BANK_SPEND,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            txType = TransactionType.BANK_SPEND
                            deductFromBank = true
                            errorText = null
                        },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TypeChipButton(
                        label = "Pay Bill",
                        icon = Icons.Rounded.Payments,
                        selected = txType == TransactionType.PAYMENT,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            txType = TransactionType.PAYMENT
                            if (editingTx == null) deductFromBank = settings.bankAccounts.isNotEmpty()
                            errorText = null
                        },
                    )
                    TypeChipButton(
                        label = "Cashback",
                        icon = Icons.Rounded.AutoAwesome,
                        selected = txType == TransactionType.CASHBACK,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            txType = TransactionType.CASHBACK
                            errorText = null
                        },
                    )
                }
                TypeChipButton(
                    label = "Add Money / Received",
                    icon = Icons.Rounded.CallReceived,
                    selected = txType == TransactionType.BANK_CREDIT,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        txType = TransactionType.BANK_CREDIT
                        deductFromBank = true
                        errorText = null
                    },
                )
            }

            // Card Picker (for Card Spend, Pay Bill, Cashback)
            if (txType != TransactionType.BANK_SPEND && txType != TransactionType.BANK_CREDIT) {
                if (cards.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cs.errorContainer,
                    ) {
                        Text(
                            text = "Add a credit card first before logging card entries, or switch to Bank / UPI.",
                            fontSize = 12.sp,
                            color = cs.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SelectorField(
                                label = "Credit Card",
                                value = selectedCard?.let { c ->
                                    if (c.lastFour.isNotEmpty()) "${c.name} ••${c.lastFour}" else c.name
                                } ?: "Select card",
                                onClick = { cardMenuOpen = true },
                            )
                            DropdownMenu(
                                expanded = cardMenuOpen,
                                onDismissRequest = { cardMenuOpen = false },
                            ) {
                                cards.forEach { card ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (card.lastFour.isNotEmpty()) "${card.name} ••${card.lastFour}" else card.name,
                                            )
                                        },
                                        onClick = {
                                            selectedCardId = card.id
                                            selectedCycleKey = ""
                                            cardMenuOpen = false
                                        },
                                    )
                                }
                            }
                        }
                        if (txType == TransactionType.SPEND && selectedCardSummary != null) {
                            val remLimit = selectedCardSummary.remainingLimit
                            val hintText = if (remLimit != null) {
                                "Available limit: ${FinanceEngine.formatMoney(remLimit, currency)} · Outstanding ${FinanceEngine.formatMoney(selectedCardSummary.currentOutstanding, currency)}"
                            } else {
                                "Current outstanding: ${FinanceEngine.formatMoney(selectedCardSummary.currentOutstanding, currency)}"
                            }
                            Text(
                                text = hintText,
                                fontSize = 11.sp,
                                color = if (remLimit != null && remLimit < 0.0) cs.error else cs.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp),
                            )
                        }
                    }
                }
            }

            // Cashback Destination Switcher
            if (txType == TransactionType.CASHBACK) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Cashback Credit Destination",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DestinationPill(
                            label = "Reduce Card Bill",
                            selected = cashbackDest == CashbackDestination.STATEMENT,
                            modifier = Modifier.weight(1f),
                            onClick = { cashbackDest = CashbackDestination.STATEMENT },
                        )
                        DestinationPill(
                            label = "Credit to Bank",
                            selected = cashbackDest == CashbackDestination.BANK,
                            modifier = Modifier.weight(1f),
                            onClick = { cashbackDest = CashbackDestination.BANK },
                        )
                    }
                }
            }

            // Amount + Quick Fill buttons
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorText = null
                    },
                    label = { Text("Amount (${currency.symbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (txType == TransactionType.PAYMENT && selectedCardSummary != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (selectedCardSummary.upcomingBillAmount > 0.0) {
                            FilledTonalButton(
                                onClick = { amountText = formatInputNumber(selectedCardSummary.upcomingBillAmount) },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(30.dp),
                            ) {
                                Text(
                                    text = "Bill Due ${FinanceEngine.formatMoney(selectedCardSummary.upcomingBillAmount, currency)}",
                                    fontSize = 11.sp,
                                )
                            }
                        }
                        if (selectedCardSummary.currentOutstanding > 0.0 &&
                            selectedCardSummary.currentOutstanding != selectedCardSummary.upcomingBillAmount
                        ) {
                            FilledTonalButton(
                                onClick = { amountText = formatInputNumber(selectedCardSummary.currentOutstanding) },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(30.dp),
                            ) {
                                Text(
                                    text = "Full ${FinanceEngine.formatMoney(selectedCardSummary.currentOutstanding, currency)}",
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { next ->
                        description = next
                        if (!categoryManuallyPicked) {
                            category = null
                        }
                        errorText = null
                    },
                    label = {
                        Text(
                            when (txType) {
                                TransactionType.SPEND -> "Description (e.g. Swiggy, Fuel, Amazon)"
                                TransactionType.BANK_SPEND -> "Description (e.g. Kirana UPI, Auto, Rent)"
                                TransactionType.BANK_CREDIT -> "Description (e.g. Received from Amit, Transfer, Salary)"
                                TransactionType.PAYMENT -> "Description (e.g. Statement Payment)"
                                TransactionType.CASHBACK -> "Description (e.g. 5% Cashback Credit)"
                            },
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (txType == TransactionType.CASHBACK || txType == TransactionType.BANK_CREDIT) {
                    val quickLabels = if (txType == TransactionType.CASHBACK) {
                        listOf("Statement Cashback", "5% Cashback", "UPI Cashback")
                    } else {
                        listOf("Bank Transfer", "Friend Repayment", "Salary", "Refund")
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        quickLabels.forEach { quickLabel ->
                            Surface(
                                modifier = Modifier.clickable { description = quickLabel },
                                shape = RoundedCornerShape(50),
                                color = extras.surfaceHigh,
                            ) {
                                Text(
                                    text = quickLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Date Picker with Today / Yesterday 1-tap chips
            val yesterdayDate = remember(todayDate) { FinanceEngine.addDaysToDateString(todayDate, -1) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val isToday = dateStr == todayDate
                    val isYesterday = dateStr == yesterdayDate
                    Surface(
                        modifier = Modifier.clickable { dateStr = todayDate },
                        shape = RoundedCornerShape(50),
                        color = if (isToday) cs.primaryContainer else extras.surfaceHigh,
                    ) {
                        Text(
                            text = "Today",
                            fontSize = 12.sp,
                            fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isToday) cs.onPrimaryContainer else cs.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    Surface(
                        modifier = Modifier.clickable { dateStr = yesterdayDate },
                        shape = RoundedCornerShape(50),
                        color = if (isYesterday) cs.primaryContainer else extras.surfaceHigh,
                    ) {
                        Text(
                            text = "Yesterday",
                            fontSize = 12.sp,
                            fontWeight = if (isYesterday) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isYesterday) cs.onPrimaryContainer else cs.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = FinanceEngine.formatShortDate(dateStr),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.primary,
                    )
                }

                SelectorField(
                    label = "Transaction Date",
                    value = FinanceEngine.formatShortDate(dateStr),
                    trailingIcon = Icons.Rounded.CalendarMonth,
                    onClick = { showDatePicker = true },
                )
            }

            // Category Chips (for Card Spend & Bank / UPI Spend)
            if (txType == TransactionType.SPEND || txType == TransactionType.BANK_SPEND) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Category",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurfaceVariant,
                        )
                        if (!categoryManuallyPicked) {
                            Text(
                                text = "Auto: ${effectiveCategory.shortLabel}",
                                fontSize = 11.sp,
                                color = cs.primary,
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SpendingCategory.entries.forEach { cat ->
                            val selected = effectiveCategory == cat
                            val dotColor = cat.chartColor(extras.isDark)
                            Surface(
                                modifier = Modifier.clickable {
                                    category = cat
                                    categoryManuallyPicked = true
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) cs.primaryContainer else extras.surfaceHigh,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) cs.primary.copy(alpha = 0.5f) else cs.outlineVariant.copy(alpha = 0.5f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor),
                                    )
                                    Text(
                                        text = cat.shortLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reimbursable / Someone Else's Spend toggle (Card Spend only)
            if (txType == TransactionType.SPEND) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (paidByOther) cs.tertiaryContainer.copy(alpha = 0.35f) else extras.surfaceLow,
                    border = BorderStroke(
                        1.dp,
                        if (paidByOther) cs.tertiary.copy(alpha = 0.5f) else cs.outlineVariant.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { paidByOther = !paidByOther }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = paidByOther,
                                onCheckedChange = { paidByOther = it },
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Group,
                                        contentDescription = null,
                                        tint = if (paidByOther) cs.tertiary else cs.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Someone else's spend",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.onSurface,
                                    )
                                }
                                Text(
                                    text = "Keep in card bill, exclude from my final balance & budget",
                                    fontSize = 11.sp,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }

                        if (paidByOther) {
                            OutlinedTextField(
                                value = otherPersonName,
                                onValueChange = { otherPersonName = it },
                                label = { Text("Who will pay back? (Optional)") },
                                placeholder = { Text("e.g. Friend, Amit, Office") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { reimbursed = !reimbursed }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = reimbursed,
                                    onCheckedChange = { reimbursed = it },
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Already paid back / settled",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = cs.onSurface,
                                    )
                                    Text(
                                        text = "Mark settled once they reimburse you",
                                        fontSize = 11.sp,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Target Statement Picker (for Pay Bill or Statement Cashback)
            val showStatementPicker = selectedCardSummary != null &&
                (txType == TransactionType.PAYMENT ||
                    (txType == TransactionType.CASHBACK && cashbackDest == CashbackDestination.STATEMENT)) &&
                selectedCardSummary.generatedStatements.isNotEmpty()

            if (showStatementPicker && selectedCardSummary != null) {
                val chosenStmt = selectedCardSummary.generatedStatements.firstOrNull { it.cycleKey == selectedCycleKey }
                Box(modifier = Modifier.fillMaxWidth()) {
                    SelectorField(
                        label = "Apply To Statement",
                        value = if (chosenStmt != null) {
                            "Statement ${FinanceEngine.formatDayMonth(chosenStmt.statementDate)} (Due ${FinanceEngine.formatMoney(chosenStmt.remainingAmount, currency)})"
                        } else {
                            "Auto (Oldest Unpaid First)"
                        },
                        onClick = { cycleMenuOpen = true },
                    )
                    DropdownMenu(
                        expanded = cycleMenuOpen,
                        onDismissRequest = { cycleMenuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Auto (Oldest Unpaid First)") },
                            onClick = {
                                selectedCycleKey = ""
                                cycleMenuOpen = false
                            },
                        )
                        selectedCardSummary.generatedStatements.forEach { stmt ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "${FinanceEngine.formatDayMonth(stmt.statementDate)} · Rem ${FinanceEngine.formatMoney(stmt.remainingAmount, currency)}",
                                    )
                                },
                                onClick = {
                                    selectedCycleKey = stmt.cycleKey
                                    cycleMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }

            // Bank Account Selector & Balance Adjustment toggle
            val showBankSection = txType == TransactionType.BANK_SPEND ||
                txType == TransactionType.BANK_CREDIT ||
                txType == TransactionType.PAYMENT ||
                (txType == TransactionType.CASHBACK && cashbackDest == CashbackDestination.BANK)

            if (showBankSection) {
                if (settings.bankAccounts.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extras.surfaceHigh,
                    ) {
                        Text(
                            text = "No bank accounts configured yet. Add one from Bank Balance on the Dashboard.",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                } else {
                    if (txType == TransactionType.PAYMENT || txType == TransactionType.BANK_SPEND || txType == TransactionType.BANK_CREDIT) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { deductFromBank = !deductFromBank }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = deductFromBank,
                                onCheckedChange = { deductFromBank = it },
                            )
                            Text(
                                text = when (txType) {
                                    TransactionType.BANK_SPEND -> "Deduct amount from bank balance"
                                    TransactionType.BANK_CREDIT -> "Add amount to bank balance"
                                    else -> "Deduct bill payment from bank balance"
                                },
                                fontSize = 13.sp,
                                color = cs.onSurface,
                            )
                        }
                    }

                    val needsBankPicker = (txType == TransactionType.CASHBACK && cashbackDest == CashbackDestination.BANK) ||
                        deductFromBank

                    if (needsBankPicker) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SelectorField(
                                label = if (txType == TransactionType.CASHBACK || txType == TransactionType.BANK_CREDIT) {
                                    "Credit To Bank Account"
                                } else {
                                    "Bank Account"
                                },
                                value = selectedBank?.let {
                                    "${it.name} (${FinanceEngine.formatMoney(it.balance, currency)})"
                                } ?: "Select bank account",
                                onClick = { bankMenuOpen = true },
                            )
                            DropdownMenu(
                                expanded = bankMenuOpen,
                                onDismissRequest = { bankMenuOpen = false },
                            ) {
                                settings.bankAccounts.forEach { acc ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${acc.name} · ${FinanceEngine.formatMoney(acc.balance, currency)}")
                                        },
                                        onClick = {
                                            selectedBankId = acc.id
                                            bankMenuOpen = false
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (projectedBankPreview != null) {
                        val (bankName, nextBal) = projectedBankPreview
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.surfaceLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "$bankName after save",
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                )
                                Text(
                                    text = FinanceEngine.formatMoney(nextBal, currency),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = MonoFontFamily,
                                    color = if (nextBal < 0.0) cs.error else extras.success,
                                )
                            }
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    fontSize = 12.sp,
                    color = cs.error,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val isBankOnly = txType == TransactionType.BANK_SPEND || txType == TransactionType.BANK_CREDIT
                        if (!isBankOnly && selectedCard == null) {
                            errorText = "Please select a credit card."
                            return@Button
                        }
                        if (isBankOnly && settings.bankAccounts.isEmpty()) {
                            errorText = "Please add a bank account first."
                            return@Button
                        }
                        if (!validAmount || parsedAmount == null) {
                            errorText = "Enter a valid amount greater than 0."
                            return@Button
                        }
                        val finalDesc = description.trim().ifEmpty {
                            when (txType) {
                                TransactionType.SPEND -> "${selectedCard?.name ?: "Card"} Spend"
                                TransactionType.BANK_SPEND -> "${selectedBank?.name ?: "Bank"} UPI Spend"
                                TransactionType.BANK_CREDIT -> "Money Received (${selectedBank?.name ?: "Bank"})"
                                TransactionType.PAYMENT -> "${selectedCard?.name ?: "Card"} Bill Payment"
                                TransactionType.CASHBACK -> "${selectedCard?.name ?: "Card"} Cashback"
                            }
                        }
                        onSave(
                            TransactionInput(
                                id = editingTx?.id,
                                cardId = if (isBankOnly) "" else selectedCard!!.id,
                                type = txType,
                                amount = parsedAmount,
                                description = finalDesc,
                                category = if (txType == TransactionType.SPEND || txType == TransactionType.BANK_SPEND) {
                                    effectiveCategory
                                } else {
                                    null
                                },
                                date = dateStr,
                                statementCycleKey = selectedCycleKey.takeIf { it.isNotBlank() },
                                deductFromBank = when (txType) {
                                    TransactionType.PAYMENT -> deductFromBank
                                    TransactionType.BANK_SPEND, TransactionType.BANK_CREDIT -> deductFromBank
                                    else -> null
                                },
                                bankAccountId = selectedBank?.id,
                                cashbackDestination = if (txType == TransactionType.CASHBACK) cashbackDest else null,
                                paidByOther = txType == TransactionType.SPEND && paidByOther,
                                otherPersonName = if (txType == TransactionType.SPEND && paidByOther) {
                                    otherPersonName.trim().takeIf { it.isNotEmpty() }
                                } else {
                                    null
                                },
                                reimbursed = txType == TransactionType.SPEND && paidByOther && reimbursed,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (editingTx != null) "Save Changes" else "Save Entry")
                }
            }
        }
    }

    if (showDatePicker) {
        LedgerDatePickerDialog(
            initialDate = dateStr,
            onDismiss = { showDatePicker = false },
            onDateSelected = { picked ->
                dateStr = picked
                showDatePicker = false
            },
        )
    }
}

@Composable
private fun TypeChipButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) cs.primaryContainer else extras.surfaceHigh,
        border = BorderStroke(
            1.dp,
            if (selected) cs.primary.copy(alpha = 0.5f) else cs.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DestinationPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) extras.successContainer else extras.surfaceHigh,
        border = BorderStroke(
            1.dp,
            if (selected) extras.success.copy(alpha = 0.5f) else cs.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Box(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) extras.onSuccessContainer else cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SelectorField(
    label: String,
    value: String,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.ArrowDropDown,
    onClick: () -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = extras.surfaceLow,
        border = BorderStroke(1.dp, cs.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 11.sp, color = cs.onSurfaceVariant)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardFormSheet(
    editingCard: CreditCard?,
    currency: CurrencyCode,
    todayDate: String,
    onDismiss: () -> Unit,
    onSave: (CardInput) -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(editingCard?.name ?: "") }
    var lastFour by remember { mutableStateOf(editingCard?.lastFour ?: "") }
    var limitText by remember { mutableStateOf(editingCard?.limit?.let { formatInputNumber(it) } ?: "") }
    var monthlyBudgetText by remember { mutableStateOf(editingCard?.monthlyBudget?.let { formatInputNumber(it) } ?: "") }
    var billingDayText by remember { mutableStateOf((editingCard?.billingDay ?: 15).toString()) }
    var dueDayText by remember { mutableStateOf((editingCard?.dueDay ?: 5).toString()) }
    var dueDateOverride by remember { mutableStateOf(editingCard?.dueDateOverride ?: "") }
    var colorToken by remember { mutableStateOf(editingCard?.colorToken ?: CardColorToken.TEAL) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDueDatePicker by remember { mutableStateOf(false) }

    val parsedBillingDay = billingDayText.toIntOrNull()?.coerceIn(1, 31)
    val parsedDueDay = dueDayText.toIntOrNull()?.coerceIn(1, 31)
    val validDueOverride = dueDateOverride.takeIf { FinanceEngine.isValidCalendarDate(it) }
    val preview = remember(parsedBillingDay, parsedDueDay, todayDate, validDueOverride) {
        if (parsedBillingDay != null && parsedDueDay != null) {
            FinanceEngine.previewCardSchedule(
                billingDay = parsedBillingDay,
                dueDay = parsedDueDay,
                today = todayDate,
                dueDateOverride = validDueOverride,
            )
        } else {
            null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.surfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (editingCard != null) "Edit Credit Card" else "Add Credit Card",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorText = null },
                label = { Text("Card Name (e.g. Axis Ace, HDFC Millennia)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = lastFour,
                    onValueChange = { lastFour = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("Last 4 (Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text("Limit (${currency.symbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1.2f),
                )
            }

            OutlinedTextField(
                value = monthlyBudgetText,
                onValueChange = { monthlyBudgetText = it; errorText = null },
                label = { Text("Monthly Spend Cap for Card (${currency.symbol}, Optional)") },
                placeholder = { Text("Alerts you at 80% & 100% spend on this card") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Billing Cycle & Bill Due Date",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = billingDayText,
                        onValueChange = { billingDayText = it.filter { ch -> ch.isDigit() }.take(2); errorText = null },
                        label = { Text("Statement Day (1–31)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = dueDayText,
                        onValueChange = { dueDayText = it.filter { ch -> ch.isDigit() }.take(2); errorText = null },
                        label = { Text("Bill Due Day (1–31)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    )
                }

                // 1-tap grace period presets (+15d, +18d, +20d after statement day)
                if (parsedBillingDay != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Due after bill:",
                            fontSize = 11.sp,
                            color = cs.onSurfaceVariant,
                        )
                        listOf(15, 18, 20).forEach { offset ->
                            val suggestedDay = FinanceEngine.computeDueDayFromOffset(parsedBillingDay, offset, todayDate)
                            Surface(
                                modifier = Modifier.clickable {
                                    dueDayText = suggestedDay.toString()
                                    errorText = null
                                },
                                shape = RoundedCornerShape(50),
                                color = extras.surfaceHigh,
                            ) {
                                Text(
                                    text = "+${offset}d (${FinanceEngine.formatOrdinalDay(suggestedDay)})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.primary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                // Optional exact calendar Bill Due Date picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        SelectorField(
                            label = "Exact Bill Due Date (Optional)",
                            value = if (validDueOverride != null) {
                                FinanceEngine.formatShortDate(validDueOverride)
                            } else {
                                "Auto from monthly due day"
                            },
                            trailingIcon = Icons.Rounded.CalendarMonth,
                            onClick = { showDueDatePicker = true },
                        )
                    }
                    if (validDueOverride != null) {
                        CircleIconButton(
                            onClick = { dueDateOverride = "" },
                            size = 40.dp,
                            containerColor = extras.surfaceHigh,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear exact due date",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            if (preview != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extras.surfaceLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (validDueOverride != null) "Cycle Preview (Custom Due Date Set)" else "Cycle Preview",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary,
                        )
                        Text(
                            text = "Current cycle: ${FinanceEngine.formatDayMonth(preview.currentCycleStart)} – ${FinanceEngine.formatDayMonth(preview.nextStatementDate)} (Due ${FinanceEngine.formatShortDate(preview.nextStatementDueDate)})",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                        )
                        Text(
                            text = "Latest bill: ${FinanceEngine.formatDayMonth(preview.latestStatementDate)} (Due ${FinanceEngine.formatShortDate(preview.latestStatementDueDate)})",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            // 6 Card Color Circles
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Card Accent Color", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CardColorToken.entries.forEach { token ->
                        val selected = token == colorToken
                        val swatch = token.swatchColor(extras.isDark)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .then(
                                    if (selected) {
                                        Modifier.border(2.5.dp, cs.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { colorToken = token },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = token.label,
                                    tint = if (extras.isDark) Color(0xFF131314) else Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(errorText!!, fontSize = 12.sp, color = cs.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val bDay = billingDayText.toIntOrNull()
                        val dDay = dueDayText.toIntOrNull()
                        val parsedLimit = limitText.trim().replace(",", "").takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                        val parsedCardBudget = monthlyBudgetText.trim().replace(",", "").takeIf { it.isNotEmpty() }?.toDoubleOrNull()

                        if (trimmedName.isEmpty()) {
                            errorText = "Card name is required."
                            return@Button
                        }
                        if (bDay == null || bDay !in 1..31 || dDay == null || dDay !in 1..31) {
                            errorText = "Statement day and bill due day must be between 1 and 31."
                            return@Button
                        }
                        if (limitText.trim().isNotEmpty() && (parsedLimit == null || parsedLimit <= 0.0)) {
                            errorText = "Credit limit must be a positive number."
                            return@Button
                        }
                        if (monthlyBudgetText.trim().isNotEmpty() && (parsedCardBudget == null || parsedCardBudget <= 0.0)) {
                            errorText = "Card monthly spend cap must be a positive number."
                            return@Button
                        }

                        onSave(
                            CardInput(
                                id = editingCard?.id,
                                name = trimmedName,
                                lastFour = lastFour,
                                limit = parsedLimit,
                                billingDay = bDay,
                                dueDay = dDay,
                                dueDateOverride = validDueOverride,
                                monthlyBudget = parsedCardBudget,
                                colorToken = colorToken,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (editingCard != null) "Save Card" else "Add Card")
                }
            }
        }
    }

    if (showDueDatePicker) {
        val seedDate = validDueOverride
            ?: preview?.latestStatementDueDate
            ?: todayDate
        LedgerDatePickerDialog(
            initialDate = seedDate,
            onDismiss = { showDueDatePicker = false },
            onDateSelected = { picked ->
                dueDateOverride = picked
                val p = FinanceEngine.parseDateParts(picked)
                dueDayText = p.day.toString()
                showDueDatePicker = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankAccountsSheet(
    settings: AppSettings,
    totalCCOutstanding: Double,
    onDismiss: () -> Unit,
    onSaveAccount: (BankAccountInput) -> Unit,
    onDeleteAccount: (String) -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val currency = settings.currency
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var editingId by remember { mutableStateOf<String?>(null) }
    var nameText by remember { mutableStateOf("") }
    var balanceText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val totalBank = FinanceEngine.getTotalBankBalance(settings)
    val netAfterCC = FinanceEngine.roundMoney(totalBank - totalCCOutstanding)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.surfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Bank Accounts",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )

            // Summary banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extras.surfaceLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Total Bank Balance", fontSize = 11.sp, color = cs.onSurfaceVariant)
                        Text(
                            text = FinanceEngine.formatMoney(totalBank, currency),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = MonoFontFamily,
                            color = cs.onSurface,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Net After CC Dues", fontSize = 11.sp, color = cs.onSurfaceVariant)
                        Text(
                            text = FinanceEngine.formatMoney(netAfterCC, currency),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = MonoFontFamily,
                            color = if (netAfterCC < 0.0) cs.error else extras.success,
                        )
                    }
                }
            }

            // Existing accounts list
            if (settings.bankAccounts.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = extras.surfaceLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        settings.bankAccounts.forEachIndexed { idx, acc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = acc.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = cs.onSurface,
                                    )
                                    Text(
                                        text = FinanceEngine.formatMoney(acc.balance, currency),
                                        fontSize = 13.sp,
                                        fontFamily = MonoFontFamily,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingId = acc.id
                                        nameText = acc.name
                                        balanceText = formatInputNumber(acc.balance)
                                        errorText = null
                                    },
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit ${acc.name}", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        if (editingId == acc.id) {
                                            editingId = null
                                            nameText = ""
                                            balanceText = ""
                                        }
                                        onDeleteAccount(acc.id)
                                    },
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete ${acc.name}",
                                        tint = cs.error,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            if (idx < settings.bankAccounts.lastIndex) {
                                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }

            // Add / Edit Bank Account Form
            Text(
                text = if (editingId != null) "Edit Account" else "Add Bank Account",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )

            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it; errorText = null },
                label = { Text("Account Name (e.g. HDFC Savings, SBI Salary)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = balanceText,
                onValueChange = { balanceText = it; errorText = null },
                label = { Text("Current Balance (${currency.symbol})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            if (errorText != null) {
                Text(errorText!!, fontSize = 12.sp, color = cs.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (editingId != null) {
                    OutlinedButton(
                        onClick = {
                            editingId = null
                            nameText = ""
                            balanceText = ""
                            errorText = null
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancel Edit")
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Done")
                    }
                }

                Button(
                    onClick = {
                        val trimmedName = nameText.trim()
                        val parsed = balanceText.trim().replace(",", "").toDoubleOrNull()
                        if (trimmedName.isEmpty()) {
                            errorText = "Enter a bank account name."
                            return@Button
                        }
                        if (parsed == null || !parsed.isFinite()) {
                            errorText = "Enter a valid balance amount."
                            return@Button
                        }
                        onSaveAccount(
                            BankAccountInput(
                                id = editingId,
                                name = trimmedName,
                                balance = parsed,
                            ),
                        )
                        editingId = null
                        nameText = ""
                        balanceText = ""
                        errorText = null
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (editingId != null) "Update Account" else "Add Account")
                }
            }
        }
    }
}

@Composable
fun DeleteTransactionDialog(
    tx: Transaction,
    bankAccounts: List<BankAccount>,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onConfirm: (adjustBankBalance: Boolean) -> Unit,
) {
    val effect = remember(tx, bankAccounts) {
        FinanceEngine.getTransactionBankEffect(tx, bankAccounts)
    }
    var adjustBank by remember(tx.id) { mutableStateOf(effect != null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Transaction?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Remove \"${tx.description}\" (${FinanceEngine.formatMoney(tx.amount, currency)})?",
                    fontSize = 14.sp,
                )
                if (effect != null) {
                    val actionLabel = if (effect.delta < 0.0) {
                        "Refund ${FinanceEngine.formatMoney(-effect.delta, currency)} back to ${effect.account.name}"
                    } else {
                        "Deduct ${FinanceEngine.formatMoney(effect.delta, currency)} back from ${effect.account.name}"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { adjustBank = !adjustBank },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = adjustBank, onCheckedChange = { adjustBank = it })
                        Text(text = actionLabel, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(adjustBank) },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun DeleteCardDialog(
    card: CreditCard,
    transactionCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete ${card.name}?") },
        text = {
            Text(
                text = if (transactionCount > 0) {
                    "This will permanently delete ${card.name} and its $transactionCount recorded ${if (transactionCount == 1) "transaction" else "transactions"}."
                } else {
                    "This will permanently remove ${card.name} from CardLedger."
                },
                fontSize = 14.sp,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text("Delete Card")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun SimpleConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message, fontSize = 14.sp) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun AppLockScreen(
    errorMessage: String?,
    onUnlockClick: () -> Unit,
    onExitApp: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    BackHandler { onExitApp() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = cs.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(cs.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Fingerprint,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer,
                    modifier = Modifier.size(38.dp),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "CardLedger Locked",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Verify with your fingerprint or screen lock to view your balances and statements.",
                fontSize = 13.sp,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = errorMessage,
                    fontSize = 12.sp,
                    color = cs.error,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onUnlockClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Unlock CardLedger", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BudgetLimitSheet(
    currentLimit: Double?,
    currentCategoryBudgets: Map<SpendingCategory, Double>,
    currentMonthSpend: Double,
    currentMonthOtherSpend: Double,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onSave: (Double?, Map<SpendingCategory, Double>) -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var limitText by remember {
        mutableStateOf(currentLimit?.takeIf { it > 0.0 }?.let { formatInputNumber(it) } ?: "")
    }
    var categoryTexts by remember {
        mutableStateOf(
            SpendingCategory.entries.associateWith { cat ->
                currentCategoryBudgets[cat]?.takeIf { it > 0.0 }?.let { formatInputNumber(it) } ?: ""
            },
        )
    }
    var showCategoryCaps by remember { mutableStateOf(currentCategoryBudgets.isNotEmpty()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedLimit = limitText.trim().replace(",", "").toDoubleOrNull()
    val presets = remember(currency) {
        if (currency == CurrencyCode.INR) {
            listOf(10_000.0, 20_000.0, 30_000.0, 50_000.0, 100_000.0)
        } else {
            listOf(500.0, 1_000.0, 2_000.0, 3_500.0, 5_000.0)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.surfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = null,
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = "Monthly Budgets",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                    )
                    Text(
                        text = "Overall card cap & per-category spending limits",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extras.surfaceLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "This month's card spend",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                        )
                        Text(
                            text = FinanceEngine.formatMoney(currentMonthSpend, currency),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = MonoFontFamily,
                            color = cs.onSurface,
                        )
                    }
                    if (currentMonthOtherSpend > 0.0) {
                        Text(
                            text = "Excludes ${FinanceEngine.formatMoney(currentMonthOtherSpend, currency)} marked as someone else's spend",
                            fontSize = 11.sp,
                            color = cs.tertiary,
                        )
                    }
                    if (parsedLimit != null && parsedLimit > 0.0) {
                        val previewPct = FinanceEngine.roundMoney((currentMonthSpend / parsedLimit) * 100.0)
                        val previewColor = when {
                            previewPct >= 100.0 -> cs.error
                            previewPct >= 80.0 -> cs.tertiary
                            else -> extras.success
                        }
                        val statusLabel = when {
                            previewPct >= 100.0 -> "Over limit by ${FinanceEngine.formatMoney(currentMonthSpend - parsedLimit, currency)}"
                            previewPct >= 80.0 -> "Approaching limit (${previewPct.toInt()}% used)"
                            else -> "${FinanceEngine.formatMoney(parsedLimit - currentMonthSpend, currency)} remaining (${previewPct.toInt()}% used)"
                        }
                        Text(
                            text = statusLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = previewColor,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = limitText,
                onValueChange = {
                    limitText = it
                    errorText = null
                },
                label = { Text("Overall Card Monthly Limit (${currency.symbol})") },
                placeholder = { Text("e.g. ${formatInputNumber(presets[1])}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Quick presets",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    presets.forEach { preset ->
                        val selected = parsedLimit == preset
                        Surface(
                            modifier = Modifier.clickable {
                                limitText = formatInputNumber(preset)
                                errorText = null
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selected) cs.primaryContainer else extras.surfaceHigh,
                            border = BorderStroke(
                                1.dp,
                                if (selected) cs.primary.copy(alpha = 0.5f) else cs.outlineVariant.copy(alpha = 0.5f),
                            ),
                        ) {
                            Text(
                                text = FinanceEngine.formatMoney(preset, currency),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Category Monthly Caps (Collapsible section)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extras.surfaceLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showCategoryCaps = !showCategoryCaps }
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Category Spending Caps (Optional)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "Set monthly limits for Food, Shopping, Fuel, Bills & more",
                                fontSize = 11.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = if (showCategoryCaps) "Hide" else "Configure",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary,
                        )
                    }

                    if (showCategoryCaps) {
                        SpendingCategory.entries.forEach { cat ->
                            val dotColor = cat.chartColor(extras.isDark)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(dotColor),
                                )
                                Text(
                                    text = cat.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = categoryTexts[cat] ?: "",
                                    onValueChange = { next ->
                                        categoryTexts = categoryTexts.toMutableMap().apply { put(cat, next) }
                                        errorText = null
                                    },
                                    placeholder = { Text("No cap", fontSize = 11.sp) },
                                    prefix = { Text(currency.symbol, fontSize = 12.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.width(126.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    fontSize = 12.sp,
                    color = cs.error,
                )
            }

            if ((currentLimit != null && currentLimit > 0.0) || currentCategoryBudgets.isNotEmpty()) {
                TextButton(
                    onClick = { onSave(null, emptyMap()) },
                    modifier = Modifier.align(Alignment.Start),
                ) {
                    Text("Clear All Budgets", color = cs.error, fontSize = 13.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val finalMonthly: Double? = if (limitText.trim().isEmpty()) {
                            null
                        } else {
                            if (parsedLimit == null || parsedLimit <= 0.0 || parsedLimit > FinanceEngine.MAX_AMOUNT) {
                                errorText = "Enter a valid monthly card limit greater than 0."
                                return@Button
                            }
                            FinanceEngine.roundMoney(parsedLimit)
                        }

                        val finalCategoryCaps = LinkedHashMap<SpendingCategory, Double>()
                        for (cat in SpendingCategory.entries) {
                            val raw = (categoryTexts[cat] ?: "").trim().replace(",", "")
                            if (raw.isEmpty()) continue
                            val parsed = raw.toDoubleOrNull()
                            if (parsed == null || parsed <= 0.0 || parsed > FinanceEngine.MAX_AMOUNT) {
                                errorText = "Enter a valid limit for ${cat.label}."
                                return@Button
                            }
                            finalCategoryCaps[cat] = FinanceEngine.roundMoney(parsed)
                        }

                        onSave(finalMonthly, finalCategoryCaps)
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Save Budgets")
                }
            }
        }
    }
}

@Composable
fun SettleOtherSpendDialog(
    tx: Transaction,
    bankAccounts: List<BankAccount>,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onConfirm: (creditToBank: Boolean, bankAccountId: String?) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalCardLedgerColors.current
    val who = tx.otherPersonName?.takeIf { it.isNotBlank() } ?: "Someone else"
    var creditToBank by remember(tx.id) { mutableStateOf(bankAccounts.isNotEmpty()) }
    var selectedBankId by remember(tx.id) { mutableStateOf(bankAccounts.firstOrNull()?.id ?: "") }
    var bankMenuOpen by remember { mutableStateOf(false) }
    val selectedBank = bankAccounts.firstOrNull { it.id == selectedBankId } ?: bankAccounts.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark as Settled?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "$who repaid ${FinanceEngine.formatMoney(tx.amount, currency)} for \"${tx.description}\"?",
                    fontSize = 14.sp,
                )
                if (bankAccounts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { creditToBank = !creditToBank },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = creditToBank, onCheckedChange = { creditToBank = it })
                        Text(
                            text = "Add ${FinanceEngine.formatMoney(tx.amount, currency)} to bank balance & log Received entry",
                            fontSize = 13.sp,
                            color = cs.onSurface,
                        )
                    }
                    if (creditToBank && selectedBank != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SelectorField(
                                label = "Credit To Bank Account",
                                value = "${selectedBank.name} (${FinanceEngine.formatMoney(selectedBank.balance, currency)})",
                                onClick = { bankMenuOpen = true },
                            )
                            DropdownMenu(
                                expanded = bankMenuOpen,
                                onDismissRequest = { bankMenuOpen = false },
                            ) {
                                bankAccounts.forEach { acc ->
                                    DropdownMenuItem(
                                        text = { Text("${acc.name} · ${FinanceEngine.formatMoney(acc.balance, currency)}") },
                                        onClick = {
                                            selectedBankId = acc.id
                                            bankMenuOpen = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Tip: Add a bank account to also auto-credit repayments into your bank balance.",
                        fontSize = 12.sp,
                        color = extras.success,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(creditToBank, selectedBank?.id) },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.successContainer,
                    contentColor = extras.onSuccessContainer,
                ),
            ) {
                Text("Mark Paid")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecurringFormSheet(
    editingItem: RecurringItem?,
    cards: List<CreditCard>,
    bankAccounts: List<BankAccount>,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onSave: (RecurringInput) -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var kind by remember { mutableStateOf(editingItem?.kind ?: RecurringKind.EMI) }
    var name by remember { mutableStateOf(editingItem?.name ?: "") }
    var amountText by remember { mutableStateOf(editingItem?.amount?.let { formatInputNumber(it) } ?: "") }
    var useCard by remember {
        mutableStateOf(
            when {
                editingItem != null -> !editingItem.cardId.isNullOrBlank()
                else -> cards.isNotEmpty()
            },
        )
    }
    var selectedCardId by remember {
        mutableStateOf(
            editingItem?.cardId?.takeIf { id -> cards.any { it.id == id } }
                ?: cards.firstOrNull()?.id
                ?: "",
        )
    }
    var selectedBankId by remember {
        mutableStateOf(
            editingItem?.bankAccountId?.takeIf { id -> bankAccounts.any { it.id == id } }
                ?: bankAccounts.firstOrNull()?.id
                ?: "",
        )
    }
    var category by remember { mutableStateOf(editingItem?.category ?: SpendingCategory.BILLS) }
    var dayText by remember { mutableStateOf((editingItem?.dayOfMonth ?: 5).toString()) }
    var totalInstText by remember { mutableStateOf((editingItem?.totalInstallments ?: 6).toString()) }
    var completedInstText by remember { mutableStateOf((editingItem?.completedInstallments ?: 0).toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    var cardMenuOpen by remember { mutableStateOf(false) }
    var bankMenuOpen by remember { mutableStateOf(false) }

    val selectedCard = cards.firstOrNull { it.id == selectedCardId }
    val selectedBank = bankAccounts.firstOrNull { it.id == selectedBankId } ?: bankAccounts.firstOrNull()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.surfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Repeat,
                        contentDescription = null,
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = if (editingItem != null) "Edit Recurring / EMI" else "Add Recurring / EMI",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                    )
                    Text(
                        text = "Track monthly subscriptions & card EMI commitments",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TypeChipButton(
                    label = "Card EMI",
                    icon = Icons.Rounded.CreditCard,
                    selected = kind == RecurringKind.EMI,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        kind = RecurringKind.EMI
                        if (cards.isNotEmpty()) useCard = true
                        errorText = null
                    },
                )
                TypeChipButton(
                    label = "Subscription",
                    icon = Icons.Rounded.Repeat,
                    selected = kind == RecurringKind.SUBSCRIPTION,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        kind = RecurringKind.SUBSCRIPTION
                        errorText = null
                    },
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorText = null },
                label = {
                    Text(if (kind == RecurringKind.EMI) "EMI Name (e.g. Phone EMI, Laptop)" else "Name (e.g. Netflix, Fiber, Gym)")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; errorText = null },
                    label = { Text("Monthly (${currency.symbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1.2f),
                )
                OutlinedTextField(
                    value = dayText,
                    onValueChange = { dayText = it.filter { ch -> ch.isDigit() }.take(2); errorText = null },
                    label = { Text("Day (1–31)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(0.8f),
                )
            }

            if (kind == RecurringKind.EMI) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = totalInstText,
                        onValueChange = { totalInstText = it.filter { ch -> ch.isDigit() }.take(3); errorText = null },
                        label = { Text("Total Months") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = completedInstText,
                        onValueChange = { completedInstText = it.filter { ch -> ch.isDigit() }.take(3); errorText = null },
                        label = { Text("Already Paid") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
                val mAmt = amountText.trim().replace(",", "").toDoubleOrNull()
                val tInst = totalInstText.toIntOrNull()
                val cInst = completedInstText.toIntOrNull() ?: 0
                if (mAmt != null && mAmt > 0.0 && tInst != null && tInst > 0) {
                    val remMonths = (tInst - cInst).coerceAtLeast(0)
                    val remTotal = FinanceEngine.roundMoney(remMonths * mAmt)
                    Text(
                        text = "$remMonths installments left · ${FinanceEngine.formatMoney(remTotal, currency)} remaining EMI principal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.primary,
                    )
                }
            }

            // Source switcher: Card vs Bank
            if (cards.isNotEmpty() && bankAccounts.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DestinationPill(
                        label = "Credit Card",
                        selected = useCard,
                        modifier = Modifier.weight(1f),
                        onClick = { useCard = true },
                    )
                    DestinationPill(
                        label = "Bank / UPI",
                        selected = !useCard,
                        modifier = Modifier.weight(1f),
                        onClick = { useCard = false },
                    )
                }
            }

            if (useCard && cards.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SelectorField(
                        label = "Billed To Credit Card",
                        value = selectedCard?.name ?: "Select card",
                        onClick = { cardMenuOpen = true },
                    )
                    DropdownMenu(
                        expanded = cardMenuOpen,
                        onDismissRequest = { cardMenuOpen = false },
                    ) {
                        cards.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.name) },
                                onClick = {
                                    selectedCardId = c.id
                                    cardMenuOpen = false
                                },
                            )
                        }
                    }
                }
            } else if (bankAccounts.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SelectorField(
                        label = "Debited From Bank Account",
                        value = selectedBank?.name ?: "Select bank account",
                        onClick = { bankMenuOpen = true },
                    )
                    DropdownMenu(
                        expanded = bankMenuOpen,
                        onDismissRequest = { bankMenuOpen = false },
                    ) {
                        bankAccounts.forEach { acc ->
                            DropdownMenuItem(
                                text = { Text(acc.name) },
                                onClick = {
                                    selectedBankId = acc.id
                                    bankMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }

            // Category chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SpendingCategory.entries.forEach { cat ->
                        val selected = category == cat
                        Surface(
                            modifier = Modifier.clickable { category = cat },
                            shape = RoundedCornerShape(50),
                            color = if (selected) cs.primaryContainer else extras.surfaceHigh,
                        ) {
                            Text(
                                text = cat.shortLabel,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(text = errorText!!, fontSize = 12.sp, color = cs.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val parsedAmount = amountText.trim().replace(",", "").toDoubleOrNull()
                        val parsedDay = dayText.toIntOrNull()
                        val parsedTotal = totalInstText.toIntOrNull()
                        val parsedCompleted = completedInstText.toIntOrNull() ?: 0

                        if (trimmedName.isEmpty()) {
                            errorText = "Enter a name for this recurring item."
                            return@Button
                        }
                        if (parsedAmount == null || parsedAmount <= 0.0 || parsedAmount > FinanceEngine.MAX_AMOUNT) {
                            errorText = "Enter a valid monthly amount."
                            return@Button
                        }
                        if (parsedDay == null || parsedDay !in 1..31) {
                            errorText = "Billing day must be between 1 and 31."
                            return@Button
                        }
                        if (kind == RecurringKind.EMI && (parsedTotal == null || parsedTotal !in 1..120)) {
                            errorText = "Total EMI months must be between 1 and 120."
                            return@Button
                        }
                        if (useCard && selectedCard == null) {
                            errorText = "Add or select a credit card first."
                            return@Button
                        }

                        onSave(
                            RecurringInput(
                                id = editingItem?.id,
                                name = trimmedName,
                                kind = kind,
                                amount = parsedAmount,
                                cardId = if (useCard) selectedCard?.id else null,
                                bankAccountId = if (!useCard) selectedBank?.id else null,
                                category = category,
                                dayOfMonth = parsedDay,
                                totalInstallments = if (kind == RecurringKind.EMI) parsedTotal else null,
                                completedInstallments = if (kind == RecurringKind.EMI) parsedCompleted else 0,
                                active = editingItem?.active ?: true,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (editingItem != null) "Save Changes" else "Save")
                }
            }
        }
    }
}


