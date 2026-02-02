package vn.vietlife.paymentservice.business.merchant.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.merchant.dto.request.SearchMerchant
import vn.vietlife.paymentservice.business.merchant.entity.Merchant
import vn.vietlife.paymentservice.business.merchant.repository.MerchantRepository
import vn.vietlife.paymentservice.integration.bank.merchant.BankMerchantClientFactory
import java.util.*

@Service
class MerchantService(
    private val merchantRepository: MerchantRepository,
    private val bankMerchantClientFactory: BankMerchantClientFactory,
) {
    fun getByMerchantId(merchantId: UUID): Merchant {
        return merchantRepository.findById(merchantId).orElseThrow {
            RuntimeException("Không tìm thấy merchant với id: $merchantId")
        }
    }

    fun searchMerchant(search: SearchMerchant, pageable: Pageable): Page<Merchant> {
        return merchantRepository.search(search, pageable)
    }

    /**
     * TODO: Enable after admin permission is granted
     */
    fun syncMerchantToHis(): String {
        throw IllegalStateException("Chưa khả dụng")
    }
}