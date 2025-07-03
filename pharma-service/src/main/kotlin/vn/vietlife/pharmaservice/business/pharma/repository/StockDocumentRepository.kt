package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument

interface StockDocumentRepository : JpaRepository<StockDocument, Long> {

    @Query(
        """
        select sd.*,c2.name as storageInName
        from pharma_stock_document sd
            left join system.sys_category c
                  on c.id = sd.purpose_id and c.is_active = true and c.is_deleted = false
            left join system.sys_storage c2
                on c2.id = sd.storage_in_id and c2.is_active = true and c2.is_deleted = false
        where (coalesce(:#{#search.stockDocPurpose},null) is null or c.code = :#{#search.stockDocPurpose.code})
        and  (coalesce(:#{#search.keyword},null) is null or lower(sd.code) like concat('%',lower(:#{#search.keyword}),'%' ) )
        and  (coalesce(:#{#search.isActive},null) is null or sd.is_active = :#{#search.isActive} )
        and  (coalesce(:#{#search.customerId},null) is null or sd.customer_id = :#{#search.customerId} )
        and sd.is_deleted = false
        order by sd.date desc
    """, nativeQuery = true
    )
    fun search(search: SearchStockDocumentRequest, pageable: Pageable): Page<StockDocumentProjection>


    fun findFirstByIdAndIsDeletedFalse(id: Long): StockDocument?

    @Query(
        """
        select c.id
        from system.sys_category c
                 join system.sys_group_category gc on gc.id = c.group_id
        where gc.code = :purposeGroupCode
          and c.code = :purposeCode
        limit 1
    """, nativeQuery = true
    )
    fun getPurposeIdByCode(
        purposeCode: String,
        purposeGroupCode: String = CategoryGroupCode.STOCK_DOC_PURPOSE.code
    ): Long
}