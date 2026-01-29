package vn.vietlife.paymentservice.integration.bank.terminal

import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.integration.bank.enum.BankType

@Component
class BankTerminalClientFactory(
    private val clients: List<BankTerminalClient>,
) {
    fun get(bank: BankType) =
        clients.firstOrNull { it.getBankType() == bank }
            ?: throw IllegalArgumentException("Không tìm thấy client cho ${bank.name}")
}