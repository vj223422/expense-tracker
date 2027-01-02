package com.expensetracker.app.data.sms

import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

data class BankDebitSms(
    val amountMinor: Long,
    val date: LocalDate,
    val merchant: String,
    val reference: String?,
)

object BankDebitSmsParser {
    private val amountRegex = Regex("(?i)\\bSent\\s*(?:Rs\\.?|INR)\\s*([0-9,]+(?:\\.[0-9]{1,2})?)")
    // HDFC card-payment confirmation: the bank says payment was "received towards"
    // the card, but from the customer's account perspective this is an outgoing payment.
    private val hdfcCardPaymentAmountRegex = Regex(
        "(?i)\\bPAYMENT\\s+OF\\s+(?:Rs\\.?|INR)\\s*([0-9,]+(?:\\.[0-9]{1,2})?)\\s+RECEIVED\\s+TOWARDS\\s+YOUR\\s+CREDIT\\s+CARD\\b"
    )
    private val hdfcCardLastFourRegex = Regex("(?i)\\bCREDIT\\s+CARD\\s+ENDING\\s+WITH\\s+(\\d{4})\\b")
    private val hdfcCardDateRegex = Regex("(?i)\\bON\\s+(\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4})\\b")
    private val merchantRegex = Regex("(?im)^\\s*To\\s+(.+?)\\s*$")
    private val inlineMerchantRegex = Regex("(?i)\\bto\\s+(.+?)\\s*\\.\\s*(?:RRN|Ref(?:erence)?)\\b")
    private val dateRegex = Regex("(?im)^\\s*On\\s*[:\\-]?\\s*(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})\\s*$")
    // Some bank UPI mandate alerts place the date on its own line (e.g. 05/11/26).
    private val standaloneDateRegex = Regex("(?im)^\\s*(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})\\s*$")
    private val inlineDateRegex = Regex("(?i)\\bon\\s+(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})\\b")
    private val referenceRegex = Regex("(?im)^\\s*Ref(?:erence)?(?:\\s+No)?\\s*[:#-]?\\s*([A-Za-z0-9-]+)\\s*$")
    private val inlineReferenceRegex = Regex("(?i)\\b(?:RRN|Ref(?:erence)?)\\s*[:#-]?\\s*([A-Za-z0-9-]+)")
    private val fromBankRegex = Regex("(?im)^\\s*From\\s+.+?\\bBank\\s+A/C\\b")
    private val dateFormats = listOf(
        DateTimeFormatter.ofPattern("d/M/yy", Locale.US),
        DateTimeFormatter.ofPattern("d/M/yyyy", Locale.US),
        DateTimeFormatter.ofPattern("d-M-yy", Locale.US),
        DateTimeFormatter.ofPattern("d-M-yyyy", Locale.US),
    )

    fun parse(message: String): BankDebitSms? {
        val normalized = message
            .replace('\r', '\n')
            .replace(Regex("[ \\t]+"), " ")
            .trim()

        val hdfcCardPayment = hdfcCardPaymentAmountRegex.find(normalized)
        if (hdfcCardPayment != null) {
            val amountMinor = runCatching {
                BigDecimal(hdfcCardPayment.groupValues[1].replace(",", ""))
                    .movePointRight(2).setScale(0).longValueExact()
            }.getOrNull()?.takeIf { it > 0L } ?: return null
            val dateText = hdfcCardDateRegex.find(normalized)?.groupValues?.getOrNull(1) ?: return null
            val date = parseDate(dateText)
            val lastFour = hdfcCardLastFourRegex.find(normalized)?.groupValues?.getOrNull(1)
            val merchant = if (lastFour != null) "HDFC Credit Card Payment ($lastFour)" else "HDFC Credit Card Payment"
            return BankDebitSms(amountMinor, date, merchant, null)
        }

        // HDFC Bank email alerts: "Rs.400.00 is debited ... towards VPA ... (payee) on dd-MM-yy"
        // The same parser is used by SMS and email ingestion, so the UPI reference can
        // be used by the caller as a stable deduplication key across both sources.
        val hdfcEmailDebit = Regex(
            "(?is)\\b(?:Rs\\.?|INR)\\s*([0-9,]+(?:\\.[0-9]{1,2})?)\\s+is\\s+debited\\s+from\\s+your\\s+account\\s+ending\\s+(\\d{4})\\s+towards\\s+VPA\\s+([^\\s]+)(?:\\s*\\(([^)]+)\\))?\\s+on\\s+(\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4})"
        ).find(normalized)
        if (hdfcEmailDebit != null) {
            val amountMinor = runCatching {
                BigDecimal(hdfcEmailDebit.groupValues[1].replace(",", ""))
                    .movePointRight(2).setScale(0).longValueExact()
            }.getOrNull()?.takeIf { it > 0L } ?: return null
            val date = parseDate(hdfcEmailDebit.groupValues[5])
            val payee = hdfcEmailDebit.groupValues[4].trim().takeIf { it.isNotBlank() }
                ?: hdfcEmailDebit.groupValues[3].substringBefore("@").takeLast(4)
                    .let { "UPI payment ($it)" }
            val reference = Regex(
                "(?i)\\bUPI\\s+transaction\\s+reference\\s+no\\.?\\s*[:.]?\\s*([A-Za-z0-9-]+)"
            ).find(normalized)?.groupValues?.getOrNull(1)
            return BankDebitSms(amountMinor, date, payee, reference)
        }

        if (!Regex("(?i)\\bSent\\s*(?:Rs\\.?|INR)\\s*").containsMatchIn(normalized)) return null

        val hasRecipient = merchantRegex.containsMatchIn(normalized) || inlineMerchantRegex.containsMatchIn(normalized)
        val hasDate = dateRegex.containsMatchIn(normalized) ||
            standaloneDateRegex.containsMatchIn(normalized) ||
            inlineDateRegex.containsMatchIn(normalized)
        val hasReference = referenceRegex.containsMatchIn(normalized) ||
            inlineReferenceRegex.containsMatchIn(normalized)
        // HDFC/KreditBee UPI mandate messages use "Sent Rs...", "To ...",
        // a standalone date and "Ref ..." rather than the older "On ..." layout.
        val isMandateDebitFormat = Regex("(?i)\\bUPI\\s+Mandate\\b").containsMatchIn(normalized) &&
            hasRecipient && hasDate
        val isLineBasedFormat = hasRecipient && dateRegex.containsMatchIn(normalized)
        val isInlineFormat = inlineMerchantRegex.containsMatchIn(normalized) &&
            inlineDateRegex.containsMatchIn(normalized) &&
            inlineReferenceRegex.containsMatchIn(normalized)
        if (!isLineBasedFormat && !isInlineFormat && !isMandateDebitFormat) return null

        val amountText = amountRegex.find(normalized)?.groupValues?.getOrNull(1) ?: return null
        val amountMinor = runCatching {
            BigDecimal(amountText.replace(",", ""))
                .movePointRight(2)
                .setScale(0)
                .longValueExact()
        }.getOrNull()?.takeIf { it > 0L } ?: return null

        val merchant = merchantRegex.find(normalized)?.groupValues?.getOrNull(1)?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: inlineMerchantRegex.find(normalized)?.groupValues?.getOrNull(1)?.trim()
                ?.takeIf { it.isNotBlank() }
            ?: return null

        val dateText = dateRegex.find(normalized)?.groupValues?.getOrNull(1)
            ?: standaloneDateRegex.find(normalized)?.groupValues?.getOrNull(1)
            ?: inlineDateRegex.find(normalized)?.groupValues?.getOrNull(1)
        val date = dateText?.let(::parseDate) ?: return null

        val reference = referenceRegex.find(normalized)?.groupValues?.getOrNull(1)?.trim()
            ?: inlineReferenceRegex.find(normalized)?.groupValues?.getOrNull(1)?.trim()

        fromBankRegex.containsMatchIn(normalized)

        return BankDebitSms(
            amountMinor = amountMinor,
            date = date,
            merchant = merchant,
            reference = reference,
        )
    }

    private fun parseDate(value: String): LocalDate =
        dateFormats.firstNotNullOfOrNull { formatter ->
            try {
                LocalDate.parse(value, formatter)
            } catch (_: DateTimeParseException) {
                null
            }
        } ?: LocalDate.now()
}
