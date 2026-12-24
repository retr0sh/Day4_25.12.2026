package com.finpulse.feature.settings.domain

import com.finpulse.core.data.repository.TransactionRepository
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.model.TransactionType
import javax.inject.Inject

class ExportCsvUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(): String {
        val rows = transactionRepository.exportAll()
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.append("Дата;Тип;Категория;Счёт;Сумма;Валюта;Комментарий;Статус\n")
        rows.forEach { details ->
            val tx = details.transaction
            val typeLabel = when (tx.type) {
                TransactionType.INCOME -> "Доход"
                TransactionType.EXPENSE -> "Расход"
                TransactionType.TRANSFER -> "Перевод"
            }
            val category = if (tx.type == TransactionType.TRANSFER) {
                "Перевод"
            } else {
                details.categoryTitle ?: "Без категории"
            }
            val account = if (tx.type == TransactionType.TRANSFER && details.transferAccountName != null) {
                "${details.accountName} → ${details.transferAccountName}"
            } else {
                details.accountName
            }
            sb.append(csv(DateTimeUtils.dateTime(tx.timestamp))).append(';')
                .append(csv(typeLabel)).append(';')
                .append(csv(category)).append(';')
                .append(csv(account)).append(';')
                .append(MoneyFormatter.formatPlain(tx.amount)).append(';')
                .append(details.accountCurrency.isoCode).append(';')
                .append(csv(tx.note)).append(';')
                .append(tx.syncStatus.name).append('\n')
        }
        return sb.toString()
    }

    private fun csv(value: String): String {
        val needsQuotes = value.any { it == ';' || it == '"' || it == '\n' || it == '\r' }
        val escaped = value.replace("\"", "\"\"")
        return if (needsQuotes) "\"$escaped\"" else escaped
    }
}
