package vn.vietlife.paymentservice.integration.bank.qr

import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.integration.bank.enum.BankType

@Component
class BankQrClientFactory(
    private val clients: List<BankQrClient>,
) {
    fun get(bank: BankType) =
        clients.firstOrNull { it.getBankType() == bank }
            ?: throw IllegalArgumentException("No client found for ${bank.name}")
}