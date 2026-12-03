package com.rahul2327.cardledger.data

import com.rahul2327.cardledger.domain.FinanceEngine
import com.rahul2327.cardledger.model.AppSettings
import com.rahul2327.cardledger.model.CreditCard
import com.rahul2327.cardledger.model.Transaction
import com.rahul2327.cardledger.model.TransactionType
import java.util.Locale

object CsvExporter {

    private fun escapeCell(raw: String?): String {
        val cleaned = (raw ?: "").replace("\r\n", " ").replace("\n", " ").replace("\r", " ")
        // Neutralize spreadsheet formula injection (=, +, -, @, tab)
        val safe = if (cleaned.isNotEmpty() && cleaned[0] in charArrayOf('=', '+', '-', '@', '\t')) {
            "'$cleaned"
        } else {
            cleaned
        }
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun formatCsvAmount(amount: Double): String =
        String.format(Locale.US, "%.2f", FinanceEngine.roundMoney(amount))

    fun buildTransactionsCsv(
        settings: AppSettings,
        cards: List<CreditCard>,
        transactions: List<Transaction>,
    ): String {
        val cardById = cards.associateBy { it.id }
        val bankById = settings.bankAccounts.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine(
            "Date,Type,Description,Category,Card,Bank Account,Amount,Currency,Paid By Other,Other Person,Reimbursed,Statement Cycle",
        )
        for (tx in transactions) {
            val typeLabel = when (tx.type) {
                TransactionType.SPEND -> "Card Spend"
                TransactionType.BANK_SPEND -> "Bank / UPI Spend"
                TransactionType.BANK_CREDIT -> "Money Received"
                TransactionType.PAYMENT -> "Bill Payment"
                TransactionType.CASHBACK -> "Cashback"
            }
            val categoryLabel = if (tx.type == TransactionType.SPEND || tx.type == TransactionType.BANK_SPEND) {
                FinanceEngine.resolveTransactionCategory(tx).label
            } else {
                ""
            }
            val cardName = cardById[tx.cardId]?.name ?: ""
            val bankName = tx.bankAccountId?.let { bankById[it]?.name } ?: ""
            val row = listOf(
                escapeCell(tx.date),
                escapeCell(typeLabel),
                escapeCell(tx.description),
                escapeCell(categoryLabel),
                escapeCell(cardName),
                escapeCell(bankName),
                formatCsvAmount(tx.amount),
                escapeCell(settings.currency.code),
                escapeCell(if (tx.paidByOther) "Yes" else "No"),
                escapeCell(tx.otherPersonName ?: ""),
                escapeCell(if (tx.paidByOther) if (tx.reimbursed) "Yes" else "No" else ""),
                escapeCell(tx.statementCycleKey ?: ""),
            )
            sb.appendLine(row.joinToString(","))
        }
        return sb.toString()
    }

    fun buildMonthlySummaryCsv(
        settings: AppSettings,
        transactions: List<Transaction>,
    ): String {
        val byMonth = LinkedHashMap<String, MutableList<Transaction>>()
        for (tx in transactions.sortedByDescending { it.date }) {
            val monthKey = tx.date.take(7)
            byMonth.getOrPut(monthKey) { mutableListOf() }.add(tx)
        }
        val sb = StringBuilder()
        sb.appendLine(
            "Month,Currency,Card Spend (Personal),Someone Else Spend,Bank / UPI Spend,Money Received,Bill Payments,Cashback,Total Personal Spend",
        )
        for ((monthKey, list) in byMonth) {
            val personalCard = FinanceEngine.roundMoney(
                list.filter { it.type == TransactionType.SPEND && !it.paidByOther }.sumOf { it.amount },
            )
            val otherCard = FinanceEngine.roundMoney(
                list.filter { it.type == TransactionType.SPEND && it.paidByOther }.sumOf { it.amount },
            )
            val bankSpend = FinanceEngine.roundMoney(
                list.filter { it.type == TransactionType.BANK_SPEND }.sumOf { it.amount },
            )
            val received = FinanceEngine.roundMoney(
                list.filter { it.type == TransactionType.BANK_CREDIT }.sumOf { it.amount },
            )
            val payments = FinanceEngine.roundMoney(
                list.filter { it.type == TransactionType.PAYMENT }.sumOf { it.amount },
            )
            val cashback = FinanceEngine.roundMoney(
                list.filter { it.type == TransactionType.CASHBACK }.sumOf { it.amount },
            )
            val totalPersonal = FinanceEngine.roundMoney(personalCard + bankSpend)

            val row = listOf(
                escapeCell(monthKey),
                escapeCell(settings.currency.code),
                formatCsvAmount(personalCard),
                formatCsvAmount(otherCard),
                formatCsvAmount(bankSpend),
                formatCsvAmount(received),
                formatCsvAmount(payments),
                formatCsvAmount(cashback),
                formatCsvAmount(totalPersonal),
            )
            sb.appendLine(row.joinToString(","))
        }
        return sb.toString()
    }
}
