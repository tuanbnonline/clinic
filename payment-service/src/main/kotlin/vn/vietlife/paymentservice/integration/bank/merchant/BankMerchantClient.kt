package vn.vietlife.paymentservice.integration.bank.merchant

import org.springframework.data.domain.Pageable
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalsNonOTPFeignRequest
import java.util.*

interface BankMerchantClient {
    fun getBankType(): BankType

    fun syncMerchant(request: MBSyncTerminalsNonOTPFeignRequest, clientMessageId: UUID = UUID.randomUUID()): Any


    fun listMerchant(
        keyword: String? = null,
        pageable: Pageable,
    ): Any
}