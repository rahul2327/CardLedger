package com.rahul2327.cardledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahul2327.cardledger.domain.FinanceEngine
import com.rahul2327.cardledger.model.AppSettings
import com.rahul2327.cardledger.model.DashboardSummary
import com.rahul2327.cardledger.model.NavTab
import com.rahul2327.cardledger.model.Transaction
import com.rahul2327.cardledger.model.TransactionModalPreset
import com.rahul2327.cardledger.model.TransactionType
import com.rahul2327.cardledger.ui.components.CircleIconButton
import com.rahul2327.cardledger.ui.components.LedgerCard
import com.rahul2327.cardledger.ui.components.SpendingChartsSection
import com.rahul2327.cardledger.ui.components.TransactionRowItem
import com.rahul2327.cardledger.ui.components.moneyText
import com.rahul2327.cardledger.ui.components.openCalendarBillReminder
import com.rahul2327.cardledger.ui.theme.LocalCardLedgerColors
import com.rahul2327.cardledger.ui.theme.MonoFontFamily
import com.rahul2327.cardledger.ui.theme.accentColor
import com.rahul2327.cardledger.ui.theme.softBgColor
import com.rahul2327.cardledger.ui.theme.swatchColor
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    settings: AppSettings,
    summary: DashboardSummary,
    transactions: List<Transaction>,
    todayDate: String,
    onNavigate: (NavTab) -> Unit,
    onSelectCardDetail: (String) -> Unit,
    onEditBankBalance: () -> Unit,
    onEditBudgetLimit: () -> Unit,
    onAddCard: () -> Unit,
    onOpenTransactionModal: (TransactionModalPreset) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onSettleOtherSpend: (Transaction) -> Unit,
    onOpenRecurring: () -> Unit,
    onLoadSampleData: () -> Unit,
) {
    val context = LocalContext.current
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val currency = settings.currency
    val isShortfall = summary.balanceAfterCCPayments < 0.0
    val cardById = remember(summary.cardSummaries) {
        summary.cardSummaries.associate { it.card.id to it.card }
    }
    val recentTxs = remember(transactions) { transactions.take(6) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Bank Balance Card
        item {
            LedgerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bank Balance",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurfaceVariant,
                        )
                        Text(
                            text = settings.bankName,
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (settings.bankAccounts.isNotEmpty()) {
                            FilledTonalButton(
                                onClick = {
                                    onOpenTransactionModal(TransactionModalPreset(type = TransactionType.BANK_CREDIT))
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = extras.successContainer,
                                    contentColor = extras.onSuccessContainer,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(36.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = onEditBankBalance,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(36.dp),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (settings.bankAccounts.size > 1) "Manage" else "Update",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = moneyText(summary.bankBalance, currency),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = MonoFontFamily,
                    color = cs.onSurface,
                )
                if (settings.bankAccounts.size > 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        settings.bankAccounts.take(3).forEach { acc ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = acc.name,
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = moneyText(acc.balance, currency),
                                    fontSize = 12.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface,
                                )
                            }
                        }
                        if (settings.bankAccounts.size > 3) {
                            Text(
                                text = "+${settings.bankAccounts.size - 3} more accounts",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = cs.primary,
                                modifier = Modifier
                                    .clickable { onEditBankBalance() }
                                    .padding(top = 2.dp),
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (settings.bankAccounts.isEmpty()) "Tap Update to add a bank account"
                        else "Available cash on hand",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }

        // 2. Total CC Outstanding Card
        item {
            LedgerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total CC Outstanding",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = Icons.Rounded.CreditCard,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = moneyText(summary.totalCCOutstanding, currency),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = MonoFontFamily,
                    color = cs.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${moneyText(summary.upcomingCCBills, currency)} billed · ${moneyText(summary.currentUnbilledTotal, currency)} unbilled",
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                )
                if (summary.totalOtherShareOutstanding > 0.0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your share ${moneyText(summary.personalCCOutstanding, currency)} · Others ${moneyText(summary.totalOtherShareOutstanding, currency)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.tertiary,
                    )
                }
                if (summary.totalCashback > 0.0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = extras.success,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${moneyText(summary.totalCashback, currency)} cashback earned",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = extras.success,
                        )
                    }
                }
            }
        }

        // 3. Upcoming CC Bills Card
        item {
            LedgerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Upcoming CC Bills",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = cs.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = moneyText(summary.upcomingCCBills, currency),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = MonoFontFamily,
                    color = cs.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                val dueSub = if (summary.upcomingDueBills.isNotEmpty()) {
                    val count = summary.upcomingDueBills.size
                    val nextDue = FinanceEngine.formatDayMonth(summary.upcomingDueBills[0].statement.dueDate)
                    "$count ${if (count == 1) "unpaid bill" else "unpaid bills"} · Next $nextDue"
                } else {
                    "All generated statements settled"
                }
                Text(text = dueSub, fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
        }

        // 4. Balance After CC Payments Focal Card
        item {
            val containerColor = if (isShortfall) cs.errorContainer else cs.primaryContainer
            val contentColor = if (isShortfall) cs.onErrorContainer else cs.onPrimaryContainer
            LedgerCard(
                containerColor = containerColor,
                borderColor = (if (isShortfall) cs.error else cs.primary).copy(alpha = 0.25f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Balance After CC Payments",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = contentColor.copy(alpha = 0.9f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = moneyText(summary.balanceAfterCCPayments, currency),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = MonoFontFamily,
                    color = contentColor,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isShortfall) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    val balanceSubtitle = if (summary.totalOtherShareOutstanding > 0.0) {
                        val personalStr = moneyText(summary.personalCCOutstanding, currency)
                        val otherStr = moneyText(summary.totalOtherShareOutstanding, currency)
                        if (isShortfall) {
                            "Shortfall — your $personalStr share exceeds bank (excl. $otherStr others)"
                        } else {
                            "Bank minus your $personalStr share (excl. $otherStr others)"
                        }
                    } else {
                        if (isShortfall) "Shortfall — CC dues exceed bank balance"
                        else "Bank balance minus total CC dues"
                    }
                    Text(
                        text = balanceSubtitle,
                        fontSize = 12.sp,
                        color = contentColor.copy(alpha = 0.85f),
                    )
                }
            }
        }

        // 4b. Monthly Card Budget Tracker & Alert Card
        item {
            val budgetLimit = summary.monthlyBudgetLimit
            val budgetPct = summary.monthlyBudgetPercent ?: 0.0
            val isOverBudget = budgetLimit != null && budgetPct >= 100.0
            val isApproachingBudget = budgetLimit != null && budgetPct >= 80.0 && !isOverBudget
            val budgetBorderColor = when {
                isOverBudget -> cs.error.copy(alpha = 0.5f)
                isApproachingBudget -> cs.tertiary.copy(alpha = 0.5f)
                else -> cs.outlineVariant.copy(alpha = 0.55f)
            }
            LedgerCard(borderColor = budgetBorderColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrackChanges,
                            contentDescription = null,
                            tint = when {
                                isOverBudget -> cs.error
                                isApproachingBudget -> cs.tertiary
                                else -> cs.primary
                            },
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = "Monthly Card Budget",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "${FinanceEngine.formatMonthYearHeader(todayDate.take(7))} · All cards",
                                fontSize = 11.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = onEditBudgetLimit,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Text(
                            text = if (budgetLimit != null || summary.categoryBudgetProgress.isNotEmpty()) "Edit" else "Set Limit",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (budgetLimit != null && budgetLimit > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = moneyText(summary.currentMonthCardSpend, currency),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = MonoFontFamily,
                                color = when {
                                    isOverBudget -> cs.error
                                    isApproachingBudget -> cs.tertiary
                                    else -> cs.onSurface
                                },
                            )
                            Text(
                                text = "/ ${moneyText(budgetLimit, currency)}",
                                fontSize = 13.sp,
                                fontFamily = MonoFontFamily,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = when {
                                isOverBudget -> cs.errorContainer
                                isApproachingBudget -> cs.tertiaryContainer
                                else -> extras.surfaceHigh
                            },
                        ) {
                            Text(
                                text = "${budgetPct.toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = MonoFontFamily,
                                color = when {
                                    isOverBudget -> cs.onErrorContainer
                                    isApproachingBudget -> cs.onTertiaryContainer
                                    else -> cs.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(extras.surfaceHigh),
                    ) {
                        val barColor = when {
                            isOverBudget -> cs.error
                            isApproachingBudget -> cs.tertiary
                            else -> cs.primary
                        }
                        val fillFraction = if (summary.currentMonthCardSpend > 0.0) {
                            (budgetPct / 100.0).toFloat().coerceIn(0.03f, 1f)
                        } else {
                            0f
                        }
                        if (fillFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fillFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(barColor),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (isOverBudget || isApproachingBudget) {
                        val alertBg = if (isOverBudget) cs.errorContainer else cs.tertiaryContainer
                        val alertFg = if (isOverBudget) cs.onErrorContainer else cs.onTertiaryContainer
                        val alertText = if (isOverBudget) {
                            "Monthly budget exceeded by ${moneyText(summary.currentMonthCardSpend - budgetLimit, currency)}"
                        } else {
                            "Approaching monthly limit — ${moneyText(budgetLimit - summary.currentMonthCardSpend, currency)} left"
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = alertBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = alertFg,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = alertText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = alertFg,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "${moneyText(budgetLimit - summary.currentMonthCardSpend, currency)} remaining this month",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                        )
                    }

                    if (summary.currentMonthOtherSpend > 0.0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Excludes ${moneyText(summary.currentMonthOtherSpend, currency)} marked as someone else's spend",
                            fontSize = 11.sp,
                            color = cs.tertiary,
                        )
                    }
                } else {
                    Text(
                        text = moneyText(summary.currentMonthCardSpend, currency),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = MonoFontFamily,
                        color = cs.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Spent across all cards this month · Set a limit for 80% alerts",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant,
                    )
                    if (summary.currentMonthOtherSpend > 0.0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Excludes ${moneyText(summary.currentMonthOtherSpend, currency)} paid by others",
                            fontSize = 11.sp,
                            color = cs.tertiary,
                        )
                    }
                }

                if (summary.categoryBudgetProgress.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Category Caps",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        summary.categoryBudgetProgress.forEach { progress ->
                            val isCatOver = progress.percent >= 100.0
                            val isCatWarn = progress.percent >= 80.0 && !isCatOver
                            val catBarColor = when {
                                isCatOver -> cs.error
                                isCatWarn -> cs.tertiary
                                else -> cs.primary
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = progress.category.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = cs.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${moneyText(progress.spent, currency, compact = true)} / ${moneyText(progress.limit, currency, compact = true)} (${progress.percent.toInt()}%)",
                                        fontSize = 11.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isCatOver) cs.error else if (isCatWarn) cs.tertiary else cs.onSurfaceVariant,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(extras.surfaceHigh),
                                ) {
                                    val frac = if (progress.spent > 0.0) {
                                        (progress.percent / 100.0).toFloat().coerceIn(0.03f, 1f)
                                    } else {
                                        0f
                                    }
                                    if (frac > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(frac)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(50))
                                                .background(catBarColor),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4c. Pending Reimbursements Card (1-Tap Settle Friend's Spend)
        if (summary.unsettledOtherSpends.isNotEmpty()) {
            item {
                val totalOwed = remember(summary.unsettledOtherSpends) {
                    FinanceEngine.roundMoney(summary.unsettledOtherSpends.sumOf { it.amount })
                }
                LedgerCard(
                    contentPadding = PaddingValues(0.dp),
                    borderColor = cs.tertiary.copy(alpha = 0.4f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.People,
                                contentDescription = null,
                                tint = cs.tertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Column {
                                Text(
                                    text = "Pending Reimbursements",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                )
                                Text(
                                    text = "${summary.unsettledOtherSpends.size} ${if (summary.unsettledOtherSpends.size == 1) "item" else "items"} owed by others",
                                    fontSize = 11.sp,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = cs.tertiaryContainer,
                        ) {
                            Text(
                                text = moneyText(totalOwed, currency),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = MonoFontFamily,
                                color = cs.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))

                    val visibleUnsettled = summary.unsettledOtherSpends.take(4)
                    visibleUnsettled.forEachIndexed { idx, tx ->
                        val cardName = cardById[tx.cardId]?.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.otherPersonName?.takeIf { it.isNotBlank() } ?: "Someone else",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = buildString {
                                        append(tx.description)
                                        if (!cardName.isNullOrBlank()) append(" · $cardName")
                                        append(" · ${FinanceEngine.formatDayMonth(tx.date)}")
                                    },
                                    fontSize = 11.sp,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = moneyText(tx.amount, currency),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = MonoFontFamily,
                                    color = cs.onSurface,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Surface(
                                    modifier = Modifier.clickable { onSettleOtherSpend(tx) },
                                    shape = RoundedCornerShape(50),
                                    color = extras.successContainer,
                                ) {
                                    Text(
                                        text = "Mark Paid",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = extras.onSuccessContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                        if (idx < visibleUnsettled.lastIndex) {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                        }
                    }

                    if (summary.unsettledOtherSpends.size > 4) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                        Text(
                            text = "View all ${summary.unsettledOtherSpends.size} in History",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = cs.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(NavTab.HISTORY) }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // 4d. Recurring Spends & EMIs Quick Banner
        if (summary.activeRecurringCount > 0) {
            item {
                LedgerCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenRecurring() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cs.secondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = null,
                                    tint = cs.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "Recurring & EMIs · ${moneyText(summary.monthlyRecurringTotal, currency)}/mo",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                )
                                Text(
                                    text = if (summary.pendingRecurringCount > 0) {
                                        "${summary.pendingRecurringCount} ${if (summary.pendingRecurringCount == 1) "item" else "items"} ready to log this month"
                                    } else {
                                        "${summary.activeRecurringCount} active · All logged for this month"
                                    },
                                    fontSize = 11.sp,
                                    color = if (summary.pendingRecurringCount > 0) cs.tertiary else cs.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // 5. 1-Tap Quick Actions Strip
        if (summary.cardSummaries.isNotEmpty() || settings.bankAccounts.isNotEmpty()) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    if (summary.cardSummaries.isNotEmpty()) {
                        item {
                            QuickActionPill(
                                label = "Card Spend",
                                icon = Icons.Rounded.CreditCard,
                                onClick = {
                                    onOpenTransactionModal(TransactionModalPreset(type = TransactionType.SPEND))
                                },
                            )
                        }
                    }
                    if (settings.bankAccounts.isNotEmpty()) {
                        item {
                            QuickActionPill(
                                label = "Add Money",
                                icon = Icons.Rounded.CallReceived,
                                onClick = {
                                    onOpenTransactionModal(TransactionModalPreset(type = TransactionType.BANK_CREDIT))
                                },
                            )
                        }
                        item {
                            QuickActionPill(
                                label = "Bank / UPI",
                                icon = Icons.Rounded.AccountBalance,
                                onClick = {
                                    onOpenTransactionModal(TransactionModalPreset(type = TransactionType.BANK_SPEND))
                                },
                            )
                        }
                    }
                    if (summary.cardSummaries.isNotEmpty()) {
                        item {
                            QuickActionPill(
                                label = "Pay Bill",
                                icon = Icons.Rounded.Payments,
                                onClick = {
                                    onOpenTransactionModal(TransactionModalPreset(type = TransactionType.PAYMENT))
                                },
                            )
                        }
                        item {
                            QuickActionPill(
                                label = "Cashback",
                                icon = Icons.Rounded.AutoAwesome,
                                onClick = {
                                    onOpenTransactionModal(TransactionModalPreset(type = TransactionType.CASHBACK))
                                },
                            )
                        }
                    }
                }
            }
        }

        // First-time empty onboarding or active ledger sections
        if (summary.cardSummaries.isEmpty()) {
            item {
                LedgerCard(contentPadding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(cs.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CreditCard,
                                contentDescription = null,
                                tint = cs.onPrimaryContainer,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Track your credit cards, cashback & bank UPI offline",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add your credit cards with billing and due dates, track cashback and direct bank/UPI spending, and keep all data privately on your phone.",
                            fontSize = 13.sp,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onAddCard,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.primaryContainer,
                                    contentColor = cs.onPrimaryContainer,
                                ),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add First Card", fontSize = 13.sp)
                            }
                            if (settings.bankAccounts.isNotEmpty()) {
                                FilledTonalButton(
                                    onClick = { onOpenTransactionModal(TransactionModalPreset(type = TransactionType.BANK_SPEND)) },
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Bank / UPI Spend", fontSize = 13.sp)
                                }
                            }
                            FilledTonalButton(
                                onClick = onLoadSampleData,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = extras.surfaceHigh,
                                    contentColor = cs.onSurface,
                                ),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = cs.primary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Load Sample Data", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            if (transactions.isNotEmpty()) {
                item {
                    SpendingChartsSection(
                        cards = emptyList(),
                        bankAccounts = settings.bankAccounts,
                        transactions = transactions,
                        currency = currency,
                        todayDate = todayDate,
                    )
                }
            }
        } else {
            // Spending Insights Charts
            if (transactions.isNotEmpty()) {
                item {
                    SpendingChartsSection(
                        cards = summary.cardSummaries.map { it.card },
                        bankAccounts = settings.bankAccounts,
                        transactions = transactions,
                        currency = currency,
                        todayDate = todayDate,
                    )
                }
            }

            // Credit Cards Overview
            item {
                LedgerCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Credit Cards Overview",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "${summary.cardSummaries.size} ${if (summary.cardSummaries.size == 1) "card" else "cards"} tracked locally",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { onNavigate(NavTab.CARDS) }) {
                            Text("Manage", fontSize = 12.sp)
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))

                    summary.cardSummaries.forEachIndexed { idx, cardSummary ->
                        val isOverLimit = cardSummary.remainingLimit != null && cardSummary.remainingLimit < 0.0
                        val utilPct = cardSummary.utilizationPercent?.coerceAtMost(100.0)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCardDetail(cardSummary.card.id) }
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(cardSummary.card.colorToken.softBgColor(extras.isDark)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = cardSummary.card.name.take(2).uppercase(),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cardSummary.card.colorToken.accentColor(extras.isDark),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = buildString {
                                            append(cardSummary.card.name)
                                            if (cardSummary.card.lastFour.isNotEmpty()) {
                                                append(" ••${cardSummary.card.lastFour}")
                                            }
                                        },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val dueLabel = cardSummary.card.dueDateOverride
                                        ?.let { "Due ${FinanceEngine.formatDayMonth(it)}" }
                                        ?: "Due ${FinanceEngine.formatOrdinalDay(cardSummary.card.dueDay)}"
                                    val upcomingBillFormatted = if (cardSummary.upcomingBillAmount > 0.0) {
                                        " · Bill ${moneyText(cardSummary.upcomingBillAmount, currency)}"
                                    } else {
                                        ""
                                    }
                                    Text(
                                        text = "Bills ${FinanceEngine.formatOrdinalDay(cardSummary.card.billingDay)} · $dueLabel$upcomingBillFormatted",
                                        fontSize = 12.sp,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = moneyText(cardSummary.currentOutstanding, currency),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = MonoFontFamily,
                                        color = cs.onSurface,
                                    )
                                    Text(
                                        text = if (cardSummary.remainingLimit != null) {
                                            if (isOverLimit) "Over by ${moneyText(abs(cardSummary.remainingLimit), currency)}"
                                            else "Avail ${moneyText(cardSummary.remainingLimit, currency, compact = true)}"
                                        } else {
                                            "Unbilled ${moneyText(cardSummary.currentUnbilledAmount, currency)}"
                                        },
                                        fontSize = 11.sp,
                                        color = if (isOverLimit) cs.error else cs.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                CircleIconButton(
                                    onClick = {
                                        onOpenTransactionModal(
                                            TransactionModalPreset(
                                                type = TransactionType.SPEND,
                                                cardId = cardSummary.card.id,
                                            ),
                                        )
                                    },
                                    size = 36.dp,
                                    containerColor = extras.surfaceHigh,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add spend on ${cardSummary.card.name}",
                                        tint = cs.onSurface,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            if (utilPct != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(extras.surfaceHigh),
                                ) {
                                    val barColor = when {
                                        isOverLimit || utilPct >= 80.0 -> cs.error
                                        utilPct >= 50.0 -> cs.tertiary
                                        else -> cardSummary.card.colorToken.swatchColor(extras.isDark)
                                    }
                                    val barFraction = if (cardSummary.currentOutstanding > 0.0 || cardSummary.remainingEmiCommitment > 0.0) {
                                        (utilPct / 100.0).toFloat().coerceIn(0.02f, 1f)
                                    } else {
                                        0f
                                    }
                                    if (barFraction > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(barFraction)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(50))
                                                .background(barColor),
                                        )
                                    }
                                }
                            }
                            val cardBudgetPct = cardSummary.monthlyBudgetPercent
                            val hasBudgetAlert = cardBudgetPct != null && cardBudgetPct >= 80.0
                            val hasEmiBlock = cardSummary.remainingEmiCommitment > 0.0
                            if (hasBudgetAlert || hasEmiBlock) {
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (hasBudgetAlert && cardBudgetPct != null) {
                                        val over = cardBudgetPct >= 100.0
                                        Text(
                                            text = "Card cap ${cardBudgetPct.toInt()}% (${moneyText(cardSummary.currentMonthSpend, currency, compact = true)})",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (over) cs.error else cs.tertiary,
                                        )
                                    }
                                    if (hasEmiBlock) {
                                        Text(
                                            text = "EMI block ${moneyText(cardSummary.remainingEmiCommitment, currency, compact = true)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = cs.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                        if (idx < summary.cardSummaries.lastIndex) {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                        }
                    }
                }
            }

            // Upcoming Payment Dates
            item {
                LedgerCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Upcoming Payment Dates",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "Generated bills awaiting settlement",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { onNavigate(NavTab.BILLS) }) {
                            Text("All Bills", fontSize = 12.sp)
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))

                    if (summary.upcomingDueBills.isEmpty()) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(extras.successContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = extras.onSuccessContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "No unpaid generated statements",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface,
                                )
                                Text(
                                    text = "You are caught up on all generated credit card bills.",
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        summary.upcomingDueBills.forEachIndexed { idx, item ->
                            val isOverdue = item.daysUntilDue < 0
                            val isUrgent = item.daysUntilDue in 0..5
                            val dueColor = when {
                                isOverdue -> cs.error
                                isUrgent -> cs.tertiary
                                else -> cs.onSurfaceVariant
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(item.card.colorToken.swatchColor(extras.isDark)),
                                            )
                                            Text(
                                                text = item.card.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = cs.onSurface,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "Statement ${FinanceEngine.formatDayMonth(item.statement.statementDate)} · Due ${FinanceEngine.formatShortDate(item.statement.dueDate)}",
                                            fontSize = 12.sp,
                                            color = cs.onSurfaceVariant,
                                        )
                                        if (item.statement.otherShareAmount > 0.0) {
                                            Text(
                                                text = "Includes ${moneyText(item.statement.otherShareAmount, currency)} others' share",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = cs.tertiary,
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = moneyText(item.statement.remainingAmount, currency),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = MonoFontFamily,
                                            color = cs.onSurface,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = if (isOverdue) Icons.Rounded.ErrorOutline else Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = dueColor,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = FinanceEngine.formatDueCountdown(item.daysUntilDue),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = dueColor,
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val statusText = FinanceEngine.formatPaymentStatusLabel(item.statement.status) +
                                        if (item.statement.paidAmount > 0.0) {
                                            " · Paid ${moneyText(item.statement.paidAmount, currency)}"
                                        } else {
                                            ""
                                        }
                                    Text(
                                        text = statusText,
                                        fontSize = 12.sp,
                                        color = cs.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircleIconButton(
                                            onClick = {
                                                openCalendarBillReminder(
                                                    context = context,
                                                    cardName = item.card.name,
                                                    amountFormatted = FinanceEngine.formatMoney(item.statement.remainingAmount, currency),
                                                    dueDate = item.statement.dueDate,
                                                )
                                            },
                                            size = 36.dp,
                                            containerColor = extras.surfaceHigh,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Event,
                                                contentDescription = "Add calendar reminder",
                                                tint = cs.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                onOpenTransactionModal(
                                                    TransactionModalPreset(
                                                        type = TransactionType.PAYMENT,
                                                        cardId = item.card.id,
                                                        amount = item.statement.remainingAmount,
                                                        description = "${item.card.name} Statement Payment",
                                                        statementCycleKey = item.statement.cycleKey,
                                                    ),
                                                )
                                            },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = cs.primaryContainer,
                                                contentColor = cs.onPrimaryContainer,
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                            modifier = Modifier.height(34.dp),
                                        ) {
                                            Text("Pay Bill", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                            if (idx < summary.upcomingDueBills.lastIndex) {
                                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }

            // Recent Transactions
            item {
                LedgerCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Recent Transactions",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "Latest card, bank UPI, cashback & bill entries",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { onNavigate(NavTab.HISTORY) }) {
                            Text("View All", fontSize = 12.sp)
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))

                    if (recentTxs.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("No transactions recorded yet.", fontSize = 13.sp, color = cs.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onOpenTransactionModal(TransactionModalPreset(type = TransactionType.SPEND)) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.primaryContainer,
                                    contentColor = cs.onPrimaryContainer,
                                ),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add First Entry", fontSize = 13.sp)
                            }
                        }
                    } else {
                        recentTxs.forEachIndexed { idx, tx ->
                            TransactionRowItem(
                                tx = tx,
                                cardById = cardById,
                                bankAccounts = settings.bankAccounts,
                                currency = currency,
                                todayDate = todayDate,
                                onEdit = onEditTransaction,
                                onDelete = onDeleteTransaction,
                                onSettleOtherSpend = onSettleOtherSpend,
                            )
                            if (idx < recentTxs.lastIndex) {
                                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }

            // Current Cycle Spending (Unbilled)
            item {
                LedgerCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Current Cycle Spending",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "Unbilled activity — not yet generated",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))

                    summary.cardSummaries.forEachIndexed { idx, cardSummary ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cardSummary.card.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Next bill ${FinanceEngine.formatDayMonth(cardSummary.nextStatementDate)} · ${cardSummary.unbilledTransactionCount} ${if (cardSummary.unbilledTransactionCount == 1) "entry" else "entries"}",
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = moneyText(cardSummary.currentUnbilledAmount, currency),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = MonoFontFamily,
                                color = cs.onSurface,
                            )
                        }
                        if (idx < summary.cardSummaries.lastIndex) {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = extras.surfaceCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = cs.onSurface,
            )
        }
    }
}
