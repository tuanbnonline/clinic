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
        select pp.*,ss.name as servicename,ssg.name as serviceGroupName
        from hms.price_policy_detail pp
            left join system.sys_service ss on pp.service_id = ss.id and ss.is_deleted = false and ss.is_active = true
            left join system.sys_service_group ssg on  pp.service_group_id = ssg.id and ssg.is_deleted=false and  ssg.is_active = true 
        where (coalesce(:#{#search.pricePolicyId},null) is null or  pp.price_policy_id = :#{#search.pricePolicyId})
    """, nativeQuery = true
    )
    fun search(search: SearchPricePolicyDetailRequest, pageable: Pageable): Page<PricePolicyDetailProjection>
}