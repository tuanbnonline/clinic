package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.projection.PromotionDiscountTierProjection
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionDiscountTierRequest
import vn.vietlife.customerservice.business.promotion.entity.PromotionDiscountTier
import java.util.*

interface PromotionDiscountTierRepository : JpaRepository<PromotionDiscountTier, UUID> {
    fun deleteAllByPromotionId(promotionId: UUID)

    @Query(
        """
        select 
            pdt.id as id,
            pdt.promotion_id as promotionId,
            pdt.service_group_id as serviceGroupId,
            sg.name as serviceGroupName,
            pdt.from_item_index as fromItemIndex,
            pdt.to_item_index as toItemIndex,
            pdt.discount_percent as discountPercent
        from hms.promotion_discount_tier pdt
            left join system.sys_service_group sg on pdt.service_group_id = sg.id and sg.is_deleted = false and sg.is_active = true
        where (coalesce(:#{#search.promotionId},null) is null or pdt.promotion_id = :#{#search.promotionId})
        and (coalesce(:#{#search.serviceGroupId},null) is null or pdt.service_group_id = :#{#search.serviceGroupId})
        and pdt.pharma_group_id is null
        order by pdt.from_item_index,pdt.to_item_index
        
    """, nativeQuery = true
    )
    fun searchService(
        search: SearchPromotionDiscountTierRequest,
        pageable: Pageable,
    ): Page<PromotionDiscountTierProjection>
    fun findAllByPromotionIdAndServiceGroupIdAndFromItemIndexLessThanAndToItemIndexGreaterThan(
        promotionId: UUID,
        serviceGroupId: UUID,
        fromItemIndexIsLessThan: Int,
        toItemIndexIsGreaterThan: Int,
    ): MutableList<PromotionDiscountTier>


    @Query(
        """
        select 
            pdt.id as id,
            pdt.promotion_id as promotionId,
            pdt.pharma_group_id as pharmaGroupId,
            fg.name as pharmaGroupName,
            pdt.from_item_index as fromItemIndex,
            pdt.to_item_index as toItemIndex,
            pdt.discount_percent as discountPercent
        from hms.promotion_discount_tier pdt
            left join system.sys_pharma_group fg on pdt.pharma_group_id = fg.id and fg.is_deleted = false and fg.is_active = true
        where (coalesce(:#{#search.promotionId},null) is null or pdt.promotion_id = :#{#search.promotionId})
        and (coalesce(:#{#search.pharmaGroupId},null) is null or pdt.pharma_group_id = :#{#search.pharmaGroupId})
        and pdt.service_group_id is null
        order by pdt.from_item_index,pdt.to_item_index
    """, nativeQuery = true
    )
    fun searchPharma(
        search: SearchPromotionDiscountTierRequest,
        pageable: Pageable,
    ): Page<PromotionDiscountTierProjection>


    @Query(
        """
        select pdt
        from PromotionDiscountTier pdt
        where pdt.promotionId = :promotionId
        and pdt.pharmaGroupId = :pharmaGroupId
        and pdt.fromItemIndex <= :index
        and :index <= pdt.toItemIndex
        
    """
    )
    fun findAllByPromotionIdAndPharmaGroupIdAndByIndex(
        promotionId: UUID,
        pharmaGroupId: UUID,
        index: Int,
    ): MutableList<PromotionDiscountTier>
}