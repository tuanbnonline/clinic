package vn.vietlife.pharmaservice.business.pharma.repository


import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres

interface StockDocumentPresRepository : JpaRepository<StockDocumentPres, Long> {

    @Query(
        """
        select sdp 
        from StockDocumentPres sdp
        where (coalesce(:#{#search.isActive},null) is null )
    """
    )
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres>


    @Query(
        """
        select sdp
        from StockDocumentPres sdp
        where (coalesce(:#{#search.isActive},null) is null )
    """
    )
    fun searchPending(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres>

}