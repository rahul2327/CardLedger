package com.rahul2327.cardledger.data

import android.content.Context
import com.rahul2327.cardledger.domain.FinanceEngine
import com.rahul2327.cardledger.model.AppSettings
import com.rahul2327.cardledger.model.AppThemePalette
import com.rahul2327.cardledger.model.BackupPayload
import com.rahul2327.cardledger.model.BankAccount
import com.rahul2327.cardledger.model.CardColorToken
import com.rahul2327.cardledger.model.CashbackDestination
import com.rahul2327.cardledger.model.CreditCard
import com.rahul2327.cardledger.model.CurrencyCode
import com.rahul2327.cardledger.model.RecurringItem
import com.rahul2327.cardledger.model.RecurringKind
import com.rahul2327.cardledger.model.SpendingCategory
import com.rahul2327.cardledger.model.ThemeMode
import com.rahul2327.cardledger.model.Transaction
import com.rahul2327.cardledger.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.abs

data class StoredData(
    val settings: AppSettings,
    val cards: List<CreditCard>,
    val transactions: List<Transaction>,
    val recurringItems: List<RecurringItem> = emptyList(),
)

sealed class BackupValidationResult {
    data class Valid(val payload: BackupPayload) : BackupValidationResult()
    data class Invalid(val error: String) : BackupValidationResult()
}

class LocalStorage(context: Context) {
    private val appContext = context.applicationContext
    private val dataFile = File(appContext.filesDir, "cardledger_data.json")
    private val tempFile = File(appContext.filesDir, "cardledger_data.json.tmp")
    private val prefs = appContext.getSharedPreferences("cardledger_prefs", Context.MODE_PRIVATE)

    fun isBiometricLockCached(): Boolean = prefs.getBoolean("biometric_lock_enabled", false)

    fun setBiometricLockCache(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_lock_enabled", enabled).apply()
    }

    fun isBillNotificationsCached(): Boolean = prefs.getBoolean("bill_notifications_enabled", false)

    fun setBillNotificationsCache(enabled: Boolean) {
        prefs.edit().putBoolean("bill_notifications_enabled", enabled).apply()
    }

    fun isHideBalancesCached(): Boolean = prefs.getBoolean("hide_balances_enabled", false)

    fun setHideBalancesCache(hidden: Boolean) {
        prefs.edit().putBoolean("hide_balances_enabled", hidden).apply()
    }

    @Synchronized
    fun loadAll(): StoredData {
        if (!dataFile.exists()) {
            val defaults = FinanceEngine.createDefaultSettings()
            setBiometricLockCache(false)
            setBillNotificationsCache(false)
            return StoredData(defaults, emptyList(), emptyList(), emptyList())
        }
        val raw = runCatching { dataFile.readText(Charsets.UTF_8) }.getOrNull()
        if (raw.isNullOrBlank()) {
            val defaults = FinanceEngine.createDefaultSettings()
            return StoredData(defaults, emptyList(), emptyList(), emptyList())
        }
        return when (val parsed = parseAndValidateBackupJson(raw)) {
            is BackupValidationResult.Valid -> {
                setBiometricLockCache(parsed.payload.settings.biometricLockEnabled)
                setBillNotificationsCache(parsed.payload.settings.billNotificationsEnabled)
                StoredData(
                    settings = parsed.payload.settings,
                    cards = parsed.payload.cards.sortedBy { it.createdAt },
                    transactions = sortTransactions(parsed.payload.transactions),
                    recurringItems = parsed.payload.recurringItems.sortedBy { it.dayOfMonth },
                )
            }
            is BackupValidationResult.Invalid -> {
                val defaults = FinanceEngine.createDefaultSettings()
                StoredData(defaults, emptyList(), emptyList(), emptyList())
            }
        }
    }

    @Synchronized
    fun saveAll(
        settings: AppSettings,
        cards: List<CreditCard>,
        transactions: List<Transaction>,
        recurringItems: List<RecurringItem> = emptyList(),
    ) {
        setBiometricLockCache(settings.biometricLockEnabled)
        setBillNotificationsCache(settings.billNotificationsEnabled)
        val json = buildBackupJson(settings, cards, transactions, recurringItems)
        tempFile.writeText(json, Charsets.UTF_8)
        if (!tempFile.renameTo(dataFile)) {
            dataFile.writeText(json, Charsets.UTF_8)
            tempFile.delete()
        }
    }

    companion object {
        fun sortTransactions(list: List<Transaction>): List<Transaction> =
            list.sortedWith(
                compareByDescending<Transaction> { it.date }
                    .thenByDescending { it.createdAt },
            )

        fun buildBackupJson(
            settings: AppSettings,
            cards: List<CreditCard>,
            transactions: List<Transaction>,
            recurringItems: List<RecurringItem> = emptyList(),
        ): String {
            val (total, bankName, normalizedAccounts) = FinanceEngine.buildBankSummaryFields(
                settings.bankAccounts,
                settings.bankUpdatedAt,
            )

            val accountsJson = JSONArray()
            for (acc in normalizedAccounts) {
                accountsJson.put(
                    JSONObject().apply {
                        put("id", acc.id)
                        put("name", acc.name)
                        put("balance", FinanceEngine.roundMoney(acc.balance))
                        put("updatedAt", acc.updatedAt)
                    },
                )
            }

            val catBudgetsJson = JSONObject()
            for ((cat, cap) in settings.categoryBudgets) {
                if (cap.isFinite() && cap > 0.0) {
                    catBudgetsJson.put(cat.wireValue, FinanceEngine.roundMoney(cap))
                }
            }

            val settingsJson = JSONObject().apply {
                put("id", "app-settings")
                put("bankBalance", total)
                put("bankName", bankName)
                put("bankUpdatedAt", settings.bankUpdatedAt)
                put("bankAccounts", accountsJson)
                put("currency", settings.currency.code)
                put("theme", settings.theme.wireValue)
                put("themePalette", settings.themePalette.wireValue)
                put("biometricLockEnabled", settings.biometricLockEnabled)
                put("billNotificationsEnabled", settings.billNotificationsEnabled)
                if (settings.monthlyCardBudget != null && settings.monthlyCardBudget > 0.0) {
                    put("monthlyCardBudget", FinanceEngine.roundMoney(settings.monthlyCardBudget))
                }
                if (catBudgetsJson.length() > 0) {
                    put("categoryBudgets", catBudgetsJson)
                }
            }

            val cardsJson = JSONArray()
            for (card in cards) {
                cardsJson.put(
                    JSONObject().apply {
                        put("id", card.id)
                        put("name", card.name)
                        put("lastFour", card.lastFour)
                        if (card.limit != null) put("limit", FinanceEngine.roundMoney(card.limit))
                        else put("limit", JSONObject.NULL)
                        put("billingDay", card.billingDay)
                        put("dueDay", card.dueDay)
                        card.dueDateOverride?.let { put("dueDateOverride", it) }
                        if (card.monthlyBudget != null && card.monthlyBudget > 0.0) {
                            put("monthlyBudget", FinanceEngine.roundMoney(card.monthlyBudget))
                        }
                        put("colorToken", card.colorToken.wireValue)
                        put("createdAt", card.createdAt)
                    },
                )
            }

            val txsJson = JSONArray()
            for (tx in transactions) {
                txsJson.put(
                    JSONObject().apply {
                        put("id", tx.id)
                        put("cardId", tx.cardId)
                        put("type", tx.type.wireValue)
                        put("amount", FinanceEngine.roundMoney(tx.amount))
                        put("description", tx.description)
                        tx.category?.let { put("category", it.wireValue) }
                        put("date", tx.date)
                        tx.statementCycleKey?.let { put("statementCycleKey", it) }
                        tx.deductFromBank?.let { put("deductFromBank", it) }
                        tx.bankAccountId?.let { put("bankAccountId", it) }
                        tx.cashbackDestination?.let { put("cashbackDestination", it.wireValue) }
                        if (tx.paidByOther) put("paidByOther", true)
                        tx.otherPersonName?.takeIf { it.isNotBlank() }?.let { put("otherPersonName", it) }
                        if (tx.reimbursed) put("reimbursed", true)
                        put("createdAt", tx.createdAt)
                        put("updatedAt", tx.updatedAt)
                    },
                )
            }

            val recurringJson = JSONArray()
            for (item in recurringItems) {
                recurringJson.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("name", item.name)
                        put("kind", item.kind.wireValue)
                        put("amount", FinanceEngine.roundMoney(item.amount))
                        item.cardId?.takeIf { it.isNotBlank() }?.let { put("cardId", it) }
                        item.bankAccountId?.takeIf { it.isNotBlank() }?.let { put("bankAccountId", it) }
                        put("category", item.category.wireValue)
                        put("dayOfMonth", item.dayOfMonth)
                        put("startMonth", item.startMonth)
                        if (item.totalInstallments != null && item.totalInstallments > 0) {
                            put("totalInstallments", item.totalInstallments)
                        }
                        put("completedInstallments", item.completedInstallments)
                        item.lastPostedMonth?.takeIf { it.isNotBlank() }?.let { put("lastPostedMonth", it) }
                        put("active", item.active)
                        put("createdAt", item.createdAt)
                    },
                )
            }

            return JSONObject().apply {
                put("schemaVersion", 2)
                put("exportedAt", FinanceEngine.nowIsoString())
                put("app", "CardLedger")
                put("settings", settingsJson)
                put("cards", cardsJson)
                put("transactions", txsJson)
                put("recurringItems", recurringJson)
            }.toString(2)
        }

        fun parseAndValidateBackupJson(rawJson: String): BackupValidationResult {
            val root = try {
                JSONObject(rawJson)
            } catch (_: Exception) {
                return BackupValidationResult.Invalid("Backup file is not valid JSON.")
            }

            val sObj = root.optJSONObject("settings")
                ?: return BackupValidationResult.Invalid("Backup is missing settings / bank balance data.")
            val cardsArr = root.optJSONArray("cards")
                ?: return BackupValidationResult.Invalid("Backup is missing the credit cards list.")
            val txArr = root.optJSONArray("transactions")
                ?: return BackupValidationResult.Invalid("Backup is missing the transactions list.")

            val nowIso = FinanceEngine.nowIsoString()
            val bankUpdatedAt = sObj.optString("bankUpdatedAt", "").ifBlank { nowIso }
            val currency = CurrencyCode.fromCode(sObj.optString("currency", "INR"))
            val theme = ThemeMode.fromWire(sObj.optString("theme", "dark"))
            val themePalette = AppThemePalette.fromWire(sObj.optString("themePalette", "ocean"))
            val biometricLock = sObj.optBoolean("biometricLockEnabled", false)

            val sanitizedAccounts = mutableListOf<BankAccount>()
            val accountsArr = sObj.optJSONArray("bankAccounts")
            if (accountsArr != null) {
                val seenIds = HashSet<String>()
                for (i in 0 until accountsArr.length()) {
                    val aObj = accountsArr.optJSONObject(i)
                        ?: return BackupValidationResult.Invalid("Bank account #${i + 1} is invalid.")
                    val id = aObj.optString("id", "").trim()
                    val name = aObj.optString("name", "").trim()
                    val balance = aObj.optDouble("balance", Double.NaN)
                    if (id.isEmpty() || name.isEmpty()) {
                        return BackupValidationResult.Invalid("Bank account #${i + 1} is missing an id or name.")
                    }
                    if (!seenIds.add(id)) {
                        return BackupValidationResult.Invalid("Duplicate bank account ID \"$id\".")
                    }
                    if (!balance.isFinite() || abs(balance) > FinanceEngine.MAX_AMOUNT) {
                        return BackupValidationResult.Invalid("Bank account \"$name\" has an invalid balance.")
                    }
                    sanitizedAccounts.add(
                        BankAccount(
                            id = id,
                            name = name.take(60),
                            balance = FinanceEngine.roundMoney(balance),
                            updatedAt = aObj.optString("updatedAt", "").ifBlank { bankUpdatedAt },
                        ),
                    )
                }
            } else {
                // Legacy v1 single-bank migration
                val legacyBalance = sObj.optDouble("bankBalance", 0.0)
                if (!legacyBalance.isFinite() || abs(legacyBalance) > FinanceEngine.MAX_AMOUNT) {
                    return BackupValidationResult.Invalid("Bank balance in backup is invalid.")
                }
                val legacyName = sObj.optString("bankName", "").trim().take(60)
                    .ifEmpty { "Primary Bank Account" }
                sanitizedAccounts.add(
                    BankAccount(
                        id = "bank-primary",
                        name = legacyName,
                        balance = FinanceEngine.roundMoney(legacyBalance),
                        updatedAt = bankUpdatedAt,
                    ),
                )
            }

            val rawBudget = if (sObj.has("monthlyCardBudget") && !sObj.isNull("monthlyCardBudget")) {
                val v = sObj.optDouble("monthlyCardBudget", Double.NaN)
                if (v.isFinite() && v > 0.0 && v <= FinanceEngine.MAX_AMOUNT) FinanceEngine.roundMoney(v) else null
            } else {
                null
            }

            val billNotifications = sObj.optBoolean("billNotificationsEnabled", false)
            val parsedCategoryBudgets = LinkedHashMap<SpendingCategory, Double>()
            val catBudgetsObj = sObj.optJSONObject("categoryBudgets")
            if (catBudgetsObj != null) {
                for (cat in SpendingCategory.entries) {
                    if (catBudgetsObj.has(cat.wireValue) && !catBudgetsObj.isNull(cat.wireValue)) {
                        val v = catBudgetsObj.optDouble(cat.wireValue, Double.NaN)
                        if (v.isFinite() && v > 0.0 && v <= FinanceEngine.MAX_AMOUNT) {
                            parsedCategoryBudgets[cat] = FinanceEngine.roundMoney(v)
                        }
                    }
                }
            }

            val (totalBalance, summaryBankName, finalAccounts) =
                FinanceEngine.buildBankSummaryFields(sanitizedAccounts, bankUpdatedAt)
            val sanitizedSettings = AppSettings(
                bankBalance = totalBalance,
                bankName = summaryBankName,
                bankUpdatedAt = bankUpdatedAt,
                bankAccounts = finalAccounts,
                currency = currency,
                theme = theme,
                themePalette = themePalette,
                biometricLockEnabled = biometricLock,
                billNotificationsEnabled = billNotifications,
                monthlyCardBudget = rawBudget,
                categoryBudgets = parsedCategoryBudgets,
            )

            val cardIds = HashSet<String>()
            val sanitizedCards = mutableListOf<CreditCard>()
            for (i in 0 until cardsArr.length()) {
                val cObj = cardsArr.optJSONObject(i)
                    ?: return BackupValidationResult.Invalid("Card entry #${i + 1} is invalid.")
                val id = cObj.optString("id", "").trim()
                val name = cObj.optString("name", "").trim()
                val billingDay = cObj.optInt("billingDay", -1)
                val dueDay = cObj.optInt("dueDay", -1)

                if (id.isEmpty() || name.isEmpty()) {
                    return BackupValidationResult.Invalid("Card entry #${i + 1} is missing an id or name.")
                }
                if (!cardIds.add(id)) {
                    return BackupValidationResult.Invalid("Duplicate credit card ID \"$id\".")
                }
                if (billingDay !in 1..31) {
                    return BackupValidationResult.Invalid("Card \"$name\" has an invalid billing day.")
                }
                if (dueDay !in 1..31) {
                    return BackupValidationResult.Invalid("Card \"$name\" has an invalid payment due day.")
                }

                val limit: Double? = if (cObj.isNull("limit") || !cObj.has("limit")) {
                    null
                } else {
                    val parsedLimit = cObj.optDouble("limit", Double.NaN)
                    if (!parsedLimit.isFinite() || parsedLimit <= 0.0 || parsedLimit > FinanceEngine.MAX_AMOUNT) {
                        return BackupValidationResult.Invalid("Card \"$name\" has an invalid credit limit.")
                    }
                    FinanceEngine.roundMoney(parsedLimit)
                }

                val rawDueOverride = cObj.optString("dueDateOverride", "").trim()
                val dueDateOverride = rawDueOverride.takeIf { FinanceEngine.isValidCalendarDate(it) }

                val cardBudget: Double? = if (cObj.has("monthlyBudget") && !cObj.isNull("monthlyBudget")) {
                    val v = cObj.optDouble("monthlyBudget", Double.NaN)
                    if (v.isFinite() && v > 0.0 && v <= FinanceEngine.MAX_AMOUNT) FinanceEngine.roundMoney(v) else null
                } else {
                    null
                }

                sanitizedCards.add(
                    CreditCard(
                        id = id,
                        name = name.take(60),
                        lastFour = cObj.optString("lastFour", "").filter { it.isDigit() }.take(4),
                        limit = limit,
                        billingDay = billingDay,
                        dueDay = dueDay,
                        dueDateOverride = dueDateOverride,
                        monthlyBudget = cardBudget,
                        colorToken = CardColorToken.fromWire(cObj.optString("colorToken", "teal")),
                        createdAt = cObj.optString("createdAt", "").ifBlank { nowIso },
                    ),
                )
            }

            val txIds = HashSet<String>()
            val sanitizedTransactions = mutableListOf<Transaction>()
            for (i in 0 until txArr.length()) {
                val tObj = txArr.optJSONObject(i)
                    ?: return BackupValidationResult.Invalid("Transaction #${i + 1} is invalid.")
                val id = tObj.optString("id", "").trim()
                val cardId = tObj.optString("cardId", "").trim()
                val type = TransactionType.fromWire(tObj.optString("type", ""))
                    ?: return BackupValidationResult.Invalid("Transaction #${i + 1} has an invalid type.")
                val amount = tObj.optDouble("amount", Double.NaN)
                val description = tObj.optString("description", "").trim()
                val date = tObj.optString("date", "").trim()

                if (id.isEmpty()) {
                    return BackupValidationResult.Invalid("Transaction #${i + 1} is missing an ID.")
                }
                if (!txIds.add(id)) {
                    return BackupValidationResult.Invalid("Duplicate transaction ID \"$id\".")
                }
                if (type != TransactionType.BANK_SPEND && type != TransactionType.BANK_CREDIT &&
                    (cardId.isEmpty() || !cardIds.contains(cardId))
                ) {
                    return BackupValidationResult.Invalid("Transaction #${i + 1} references an unknown credit card.")
                }
                if (!amount.isFinite() || amount <= 0.0 || amount > FinanceEngine.MAX_AMOUNT) {
                    return BackupValidationResult.Invalid("Transaction #${i + 1} has an invalid amount.")
                }
                if (!FinanceEngine.isValidCalendarDate(date)) {
                    return BackupValidationResult.Invalid("Transaction #${i + 1} has an invalid date.")
                }

                val defaultDesc = when (type) {
                    TransactionType.PAYMENT -> "Card Payment"
                    TransactionType.BANK_SPEND -> "Bank / UPI Spend"
                    TransactionType.BANK_CREDIT -> "Money Received"
                    TransactionType.CASHBACK -> "Card Cashback"
                    TransactionType.SPEND -> "Card Spend"
                }

                val cashbackDestination = if (type == TransactionType.CASHBACK) {
                    CashbackDestination.fromWire(tObj.optString("cashbackDestination", "statement"))
                } else {
                    null
                }

                val rawCycleKey = tObj.optString("statementCycleKey", "").trim()
                val statementCycleKey = if (
                    (type == TransactionType.PAYMENT ||
                        (type == TransactionType.CASHBACK && cashbackDestination == CashbackDestination.STATEMENT)) &&
                    FinanceEngine.isValidCalendarDate(rawCycleKey)
                ) {
                    rawCycleKey
                } else {
                    null
                }

                val deductFromBank: Boolean? = when (type) {
                    TransactionType.PAYMENT -> if (tObj.has("deductFromBank") && !tObj.isNull("deductFromBank")) {
                        tObj.optBoolean("deductFromBank", false)
                    } else {
                        null
                    }
                    TransactionType.BANK_SPEND, TransactionType.BANK_CREDIT -> if (tObj.has("deductFromBank") && !tObj.isNull("deductFromBank")) {
                        tObj.optBoolean("deductFromBank", true)
                    } else {
                        true
                    }
                    else -> null
                }

                val bankAccountId = tObj.optString("bankAccountId", "").trim().ifEmpty { null }
                val category = if (type == TransactionType.SPEND || type == TransactionType.BANK_SPEND) {
                    SpendingCategory.fromWire(tObj.optString("category", ""))
                } else {
                    null
                }

                val paidByOther = type == TransactionType.SPEND && tObj.optBoolean("paidByOther", false)
                val otherPersonName = if (paidByOther) {
                    tObj.optString("otherPersonName", "").trim().take(40).ifEmpty { null }
                } else {
                    null
                }
                val reimbursed = paidByOther && tObj.optBoolean("reimbursed", false)

                sanitizedTransactions.add(
                    Transaction(
                        id = id,
                        cardId = if (type == TransactionType.BANK_SPEND || type == TransactionType.BANK_CREDIT) "" else cardId,
                        type = type,
                        amount = FinanceEngine.roundMoney(amount),
                        description = description.take(120).ifEmpty { defaultDesc },
                        category = category,
                        date = date,
                        statementCycleKey = statementCycleKey,
                        deductFromBank = deductFromBank,
                        bankAccountId = bankAccountId,
                        cashbackDestination = cashbackDestination,
                        paidByOther = paidByOther,
                        otherPersonName = otherPersonName,
                        reimbursed = reimbursed,
                        createdAt = tObj.optString("createdAt", "").ifBlank { nowIso },
                        updatedAt = tObj.optString("updatedAt", "").ifBlank { nowIso },
                    ),
                )
            }

            val sanitizedRecurring = mutableListOf<RecurringItem>()
            val recurringArr = root.optJSONArray("recurringItems")
            if (recurringArr != null) {
                val seenRecIds = HashSet<String>()
                val defaultMonth = FinanceEngine.getTodayDateString().take(7)
                for (i in 0 until recurringArr.length()) {
                    val rObj = recurringArr.optJSONObject(i) ?: continue
                    val rId = rObj.optString("id", "").trim()
                    val rName = rObj.optString("name", "").trim()
                    val rAmount = rObj.optDouble("amount", Double.NaN)
                    if (rId.isEmpty() || rName.isEmpty() || !seenRecIds.add(rId)) continue
                    if (!rAmount.isFinite() || rAmount <= 0.0 || rAmount > FinanceEngine.MAX_AMOUNT) continue
                    val kind = RecurringKind.fromWire(rObj.optString("kind", "subscription"))
                    val rawCardId = rObj.optString("cardId", "").trim().takeIf { it.isNotEmpty() && cardIds.contains(it) }
                    val rawBankId = rObj.optString("bankAccountId", "").trim().takeIf { it.isNotEmpty() }
                    val cat = SpendingCategory.fromWire(rObj.optString("category", "bills")) ?: SpendingCategory.BILLS
                    val dayOfMonth = rObj.optInt("dayOfMonth", 1).coerceIn(1, 31)
                    val startMonth = rObj.optString("startMonth", "").trim().takeIf { it.length == 7 } ?: defaultMonth
                    val totalInst = if (rObj.has("totalInstallments") && !rObj.isNull("totalInstallments")) {
                        rObj.optInt("totalInstallments", 0).takeIf { it in 1..120 }
                    } else {
                        null
                    }
                    val completedInst = rObj.optInt("completedInstallments", 0).coerceAtLeast(0)
                    val lastPosted = rObj.optString("lastPostedMonth", "").trim().takeIf { it.length == 7 }
                    val active = rObj.optBoolean("active", true)
                    sanitizedRecurring.add(
                        RecurringItem(
                            id = rId,
                            name = rName.take(60),
                            kind = kind,
                            amount = FinanceEngine.roundMoney(rAmount),
                            cardId = rawCardId,
                            bankAccountId = if (rawCardId == null) rawBankId else null,
                            category = cat,
                            dayOfMonth = dayOfMonth,
                            startMonth = startMonth,
                            totalInstallments = if (kind == RecurringKind.EMI) (totalInst ?: 6) else totalInst,
                            completedInstallments = completedInst,
                            lastPostedMonth = lastPosted,
                            active = active,
                            createdAt = rObj.optString("createdAt", "").ifBlank { nowIso },
                        ),
                    )
                }
            }

            return BackupValidationResult.Valid(
                BackupPayload(
                    schemaVersion = 2,
                    exportedAt = root.optString("exportedAt", "").ifBlank { nowIso },
                    app = "CardLedger",
                    settings = sanitizedSettings,
                    cards = sanitizedCards,
                    transactions = sanitizedTransactions,
                    recurringItems = sanitizedRecurring,
                ),
            )
        }
    }
}
