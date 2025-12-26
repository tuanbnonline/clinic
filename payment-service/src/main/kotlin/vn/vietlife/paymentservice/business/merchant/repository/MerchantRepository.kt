package vn.vietlife.paymentservice.business.merchant.repository

import org.springframework.data.domain.Page
import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.merchant.dto.request.SearchMerchant
import vn.vietlife.paymentservice.business.merchant.entity.Merchant
import java.awt.print.Pageable
import java.util.*

interface MerchantRepository : JpaRepository<Merchant, UUID> {
    fun search(search: SearchMerchant, pageable: Pageable): Page<Merchant>
}