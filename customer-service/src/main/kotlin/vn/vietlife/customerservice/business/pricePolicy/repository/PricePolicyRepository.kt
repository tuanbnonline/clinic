package vn.vietlife.customerservice.business.pricePolicy.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.response.PricePolicyProjection
import vn.vietlife.customerservice.business.pricePolicy.entity.PricePolicy
import java.util.*

interface PricePolicyRepository : JpaRepository<PricePolicy, UUID>, PricePolicyRepositoryCustom {
    fun findByIdAndIsDeleted(
        id: UUID,
        isDeleted: Boolean = false,
    ): PricePolicy?

    @Query(
        """
        select pp.*,s.name as sitename,registerType.name as registerTypeName,
            priceType.name as priceTypeName
        from hms.price_policy pp
            left join system.sys_site s on pp.site_id = s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_category registerType on pp.register_type_id = registerType.id and registerType.is_deleted = false and registerType.is_active = true
            left join system.sys_category priceType on pp.price_type_id = priceType.id and priceType.is_deleted = false and priceType.is_active = true
        where pp.is_deleted = false
         and (coalesce(:#{#search.registerTypeId},null) is null or pp.register_type_id = :#{#search.registerTypeId}) 
         and (coalesce(:#{#search.pricePolicyId},null) is null or pp.id = :#{#search.pricePolicyId}) 
         and (coalesce(:#{#search.isOverdue},null) is null or pp.is_active = :#{!#search.isOverdue}) 
         and (coalesce(:#{#search.keyword},null) is null 
            or pp.code ilike concat('%',trim(:#{#search.keyword}),'%')  
            or pp.name ilike concat('%',trim(:#{#search.keyword}),'%')
        ) 
    """, nativeQuery = true
    )
    fun search(search: SearchPricePolicyRequest, pageable: Pageable): Page<PricePolicyProjection>
}