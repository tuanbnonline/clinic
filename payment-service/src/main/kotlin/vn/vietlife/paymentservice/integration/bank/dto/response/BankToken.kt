package vn.vietlife.paymentservice.integration.bank.dto.response

data class BankToken(
    val accessToken: String,
    val expiredIn: Long,
    val tokenType: String,
)
