package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToLong

object IndianCurrencyFormatter {

    fun formatInr(amount: Double, includeSymbol: Boolean = true): String {
        val safe = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
        val negative = safe < 0
        val absVal = kotlin.math.abs(safe)
        val whole = floor(absVal).toLong()
        val paise = ((absVal - whole) * 100.0).roundToLong()

        val wholeStr = formatIndianInteger(whole)
        val suffix = if (paise > 0) ".${paise.toString().padStart(2, '0')}" else ""
        val prefix = buildString {
            if (negative) append("-")
            if (includeSymbol) append("₹")
        }
        return "$prefix$wholeStr$suffix"
    }

    fun formatInrExactDecimals(amount: Double): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        return DecimalFormat("0.00", symbols).format(amount.coerceAtLeast(0.0))
    }

    private fun formatIndianInteger(number: Long): String {
        val s = number.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRest,$lastThree"
    }
}

object IndianNumberToWords {
    private val ones = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    fun toRupeesWords(amount: Double): String {
        val safe = amount.coerceAtLeast(0.0)
        val rupees = floor(safe).toLong()
        val paise = ((safe - rupees) * 100.0).roundToLong()

        if (rupees == 0L && paise == 0L) return "Zero Rupees Only"

        val parts = mutableListOf<String>()
        if (rupees > 0L) {
            parts.add("${convertWhole(rupees)} ${if (rupees == 1L) "Rupee" else "Rupees"}")
        }
        if (paise > 0L) {
            parts.add("${convertBelowThousand(paise.toInt())} ${if (paise == 1L) "Paisa" else "Paise"}")
        }
        return "${parts.joinToString(" and ")} Only"
    }

    private fun convertWhole(n: Long): String {
        if (n == 0L) return "Zero"
        val segments = mutableListOf<String>()

        val crores = n / 10_000_000L
        val lakhs = (n % 10_000_000L) / 100_000L
        val thousands = (n % 100_000L) / 1_000L
        val remainder = (n % 1_000L).toInt()

        if (crores > 0) segments.add("${convertWhole(crores)} Crore")
        if (lakhs > 0) segments.add("${convertBelowThousand(lakhs.toInt())} Lakh")
        if (thousands > 0) segments.add("${convertBelowThousand(thousands.toInt())} Thousand")
        if (remainder > 0) segments.add(convertBelowThousand(remainder))

        return segments.joinToString(" ")
    }

    private fun convertBelowThousand(n: Int): String {
        val parts = mutableListOf<String>()
        val hundred = n / 100
        val rem = n % 100
        if (hundred > 0) parts.add("${ones[hundred]} Hundred")
        if (rem > 0) {
            if (rem < 20) {
                parts.add(ones[rem])
            } else {
                val t = tens[rem / 10]
                val o = ones[rem % 10]
                parts.add(if (o.isNotEmpty()) "$t-$o" else t)
            }
        }
        return parts.joinToString(" ")
    }
}
