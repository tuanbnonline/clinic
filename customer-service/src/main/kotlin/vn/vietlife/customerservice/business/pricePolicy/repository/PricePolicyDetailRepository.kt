package vn.vietlife.customerservice.business.pricePolicy.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyDetailRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.response.PricePolicyDetailProjection
import vn.vietlife.customerservice.business.pricePolicy.entity.PricePolicyDetail
import java.util.*

interface PricePolicyDetailRepository : JpaRepository<PricePolicyDetail, UUID> {

    @Query(
        """
        SELECT pp.*,ss.name AS servicename,ssg.name AS serviceGroupName
        FROM hms.price_policy_detail pp
            LEFT JOIN system.sys_service ss ON pp.service_id = ss.id AND ss.is_deleted = false AND ss.is_active = true
            LEFT JOIN system.sys_service_group ssg on  pp.service_group_id = ssg.id AND ssg.is_deleted=false AND ssg.is_active = true 
        WHERE (COALESCE(:#{#search.pricePolicyId}, NULL) IS NULL or  pp.price_policy_id = :#{#search.pricePolicyId})
    """, nativeQuery = true
    )
    fun search(search: SearchPricePolicyDetailRequest, pageable: Pageable): Page<PricePolicyDetailProjection>
}