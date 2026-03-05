package vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction

import vn.vietlife.paymentservice.integration.bank.enum.BankType
import java.math.BigDecimal
import java.util.*

data class CreateQrMethodRequest(
    val paymentTransactionId: UUID,
    val amount: BigDecimal,

    val bankType: BankType,
)
