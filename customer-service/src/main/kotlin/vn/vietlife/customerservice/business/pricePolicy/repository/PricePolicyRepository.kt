package vn.vietlife.customerservice.business.pricePolicy.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.response.PricePolicyProjection
import vn.vietlife.customerservice.business.pricePolicy.entity.PricePolicy
import java.util.*

interface PricePolicyRepository : JpaRepository<PricePolicy, UUID> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): PricePolicy?

    @Query(
        """
        SELECT pp.*,s.name AS sitename,registerType.name AS registerTypeName,
            priceType.name AS priceTypeName
        FROM hms.price_policy pp
            LEFT JOIN system.sys_site s ON pp.site_id = s.id AND s.is_deleted = false AND s.is_active = true
            LEFT JOIN system.sys_category registerType ON pp.register_type_id = registerType.id AND registerType.is_deleted = false AND registerType.is_active = true
            LEFT JOIN system.sys_category priceType ON pp.price_type_id = priceType.id AND priceType.is_deleted = false AND priceType.is_active = true
        WHERE pp.is_deleted = false
         AND (COALESCE(:#{#search.registerTypeId}, NULL) IS NULL OR pp.register_type_id = :#{#search.registerTypeId}  
        ) 
         AND (COALESCE(:#{#search.keyword}, NULL) IS NULL 
            OR UNACCENT(pp.code) ILIKE CONCAT('%',trim(UNACCENT(:#{#search.keyword}, '%')))  
            OR UNACCENT(pp.name) ILIKE CONCAT('%',trim(UNACCENT(:#{#search.keyword}, '%')))
        ) 
    """, nativeQuery = true
    )
    fun search(search: SearchPricePolicyRequest, pageable: Pageable): Page<PricePolicyProjection>
}