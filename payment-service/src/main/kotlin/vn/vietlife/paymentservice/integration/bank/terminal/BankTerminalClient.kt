package vn.vietlife.paymentservice.integration.bank.terminal

import org.springframework.data.domain.Pageable
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalsNonOTPFeignRequest
import java.util.*

interface BankTerminalClient {
    fun getBankType(): BankType


    fun syncTerminal(request: MBSyncTerminalsNonOTPFeignRequest, clientMessageId: UUID = UUID.randomUUID()): Any


    fun listTerminal(
        keyword: String? = null,
        pageable: Pageable = Pageable.ofSize(Int.MAX_VALUE),
        clientMessageId: UUID = UUID.randomUUID(),
    ): Any
}