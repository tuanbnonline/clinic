package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument

interface StockDocumentRepository : JpaRepository<StockDocument, Long> {

    @Query(
        """
        select new vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentDTO(sd)
        from StockDocument sd
        where (coalesce(:#{#search.keyword},null) is null or lower(sd.code) like concat('%',lower(:#{#search.keyword}),'%' ) )
        and  (coalesce(:#{#search.isActive},null) is null or sd.isActive = :#{#search.isActive} )
        and  (coalesce(:#{#search.customerId},null) is null or sd.customerId = :#{#search.customerId} )
        and sd.isDeleted = false
    """
    )
    fun search(search: SearchStockDocumentDTO, pageable: Pageable): Page<StockDocumentDTO>


    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id: Long): StockDocument?


}