package vn.vietlife.paymentservice.business.merchant.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paymentservice.business.merchant.dto.request.SearchMerchant
import vn.vietlife.paymentservice.business.merchant.entity.Merchant
import java.util.*

interface MerchantRepository : JpaRepository<Merchant, UUID> {
    @Query(
        """
        select m from Merchant m
    """
    )
    fun search(search: SearchMerchant, pageable: Pageable): Page<Merchant>
}