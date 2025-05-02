package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail

interface StockDocumentDetailRepository : JpaRepository<StockDocumentDetail, Long> {


    @Query(
        """
        select new vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentDetailDTO(sdd)
        from StockDocumentDetail sdd
        where (coalesce(:#{#search.stockDocumentId},null) is null or sdd.psdId = :#{#search.stockDocumentId} )
        and sdd.isActive = true and sdd.isDeleted = false
    """
    )
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable): Page<StockDocumentDetailDTO>


    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id: Long): StockDocumentDetail?
}