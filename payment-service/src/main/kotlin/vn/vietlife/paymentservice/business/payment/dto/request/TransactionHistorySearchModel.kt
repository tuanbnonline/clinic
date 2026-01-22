package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate
import java.util.*

data class TransactionHistorySearchModel(
    val cashierShift: String? = null,
    val customerCode: String? = null,
    val registerCode: String? = null,
    val customerName: String? = null,
    val keywords: String? = null,
    val acceptFromDate: LocalDate? = null,
    val acceptToDate: LocalDate? = null,
    val registerTypeId: UUID? = null,
    val paymentMethodId: UUID? = null,
    val typeTransaction: String? = null,
    val profileCode: String? = null,
    val employeeName: String? = null,
    val transactionFromDate: LocalDate? = null,
    val transactionToDate: LocalDate? = null,
)