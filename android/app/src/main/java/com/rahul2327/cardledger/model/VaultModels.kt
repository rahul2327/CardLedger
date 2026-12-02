package com.rahul2327.cardledger.model

enum class CardNetwork(val wireValue: String, val label: String) {
    VISA("visa", "Visa"),
    MASTERCARD("mastercard", "Mastercard"),
    RUPAY("rupay", "RuPay"),
    AMEX("amex", "Amex"),
    DINERS("diners", "Diners"),
    DISCOVER("discover", "Discover"),
    OTHER("other", "Card");

    companion object {
        fun fromWire(raw: String?): CardNetwork =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: OTHER

        fun detectFromNumber(rawNumber: String): CardNetwork {
            val digits = rawNumber.filter { it.isDigit() }
            if (digits.isEmpty()) return OTHER
            if (digits.startsWith("4")) return VISA
            if (digits.startsWith("34") || digits.startsWith("37")) return AMEX
            if (digits.startsWith("30") || digits.startsWith("36") || digits.startsWith("38")) return DINERS
            if (digits.startsWith("60") || digits.startsWith("65") ||
                digits.startsWith("81") || digits.startsWith("82") ||
                digits.startsWith("508")
            ) {
                return RUPAY
            }
            val first2 = digits.take(2).toIntOrNull()
            val first4 = digits.take(4).toIntOrNull()
            if ((first2 != null && first2 in 51..55) || (first4 != null && first4 in 2221..2720)) {
                return MASTERCARD
            }
            if (digits.startsWith("6011") || digits.startsWith("644")) return DISCOVER
            return OTHER
        }
    }
}

data class VaultCard(
    val id: String,
    val nickname: String,
    val bankName: String,
    val cardholderName: String,
    val cardNumber: String, // digits only
    val expiryMonth: String, // MM
    val expiryYear: String, // YY
    val cvv: String,
    val pin: String? = null,
    val network: CardNetwork = CardNetwork.OTHER,
    val colorToken: CardColorToken = CardColorToken.INDIGO,
    val notes: String? = null,
    val createdAt: String,
    val updatedAt: String,
)

data class VaultCardInput(
    val id: String? = null,
    val nickname: String,
    val bankName: String,
    val cardholderName: String,
    val cardNumber: String,
    val expiryMonth: String,
    val expiryYear: String,
    val cvv: String,
    val pin: String? = null,
    val network: CardNetwork,
    val colorToken: CardColorToken,
    val notes: String? = null,
)

fun formatCardNumberGrouped(rawDigits: String, masked: Boolean): String {
    val digits = rawDigits.filter { it.isDigit() }
    if (digits.isEmpty()) return "••••  ••••  ••••  ••••"
    if (masked) {
        val last4 = digits.takeLast(4)
        return when {
            digits.length == 15 -> "••••  ••••••  •${last4.takeLast(4)}"
            digits.length <= 4 -> "••••  $last4"
            else -> "••••  ••••  ••••  $last4"
        }
    }
    return if (digits.length == 15) {
        "${digits.substring(0, 4)}  ${digits.substring(4, 10)}  ${digits.substring(10)}"
    } else {
        digits.chunked(4).joinToString("  ")
    }
}
