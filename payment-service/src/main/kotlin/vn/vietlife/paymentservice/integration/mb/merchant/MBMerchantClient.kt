package vn.vietlife.paymentservice.integration.mb.merchant

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.merchant.BankMerchantClient
import vn.vietlife.paymentservice.integration.mb.auth.MBTokenProvider
import vn.vietlife.paymentservice.integration.mb.client.MBFeignClient
import vn.vietlife.paymentservice.integration.mb.config.MBProperties
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalsNonOTPFeignRequest
import java.util.*

@Component
@Qualifier("mbMerchant")
class MBMerchantClient(
    private val mbFeignClient: MBFeignClient,
    private val tokenProvider: MBTokenProvider,
    private val props: MBProperties,
) : BankMerchantClient {
    override fun getBankType(): BankType = BankType.MB

    override fun syncMerchant(
        request: MBSyncTerminalsNonOTPFeignRequest,
        clientMessageId: UUID,
    ): Any {
        TODO("Not yet implemented")
    }

    override fun listMerchant(keyword: String?, pageable: Pageable): Any {
        TODO("Not yet implemented")
    }
}