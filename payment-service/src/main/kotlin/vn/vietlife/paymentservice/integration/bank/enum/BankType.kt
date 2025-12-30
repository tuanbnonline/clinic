package vn.vietlife.paymentservice.integration.bank.enum

enum class BankType(
    val code: String,
    val qrBeanName: String,
    val terminalBeanName: String,
) {
    MB("MB", "mbQr", "mbTerminal")
}