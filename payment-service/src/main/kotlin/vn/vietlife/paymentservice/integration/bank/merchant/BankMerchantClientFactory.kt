package vn.vietlife.paymentservice.integration.bank.merchant

import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.integration.bank.enum.BankType

@Component
class BankMerchantClientFactory(
    private val clients: List<BankMerchantClient>,
) {
    fun get(bank: BankType) =
        clients.firstOrNull { it.getBankType() == bank }
            ?: throw IllegalArgumentException("Không tìm thấy client cho ${bank.name}")
}