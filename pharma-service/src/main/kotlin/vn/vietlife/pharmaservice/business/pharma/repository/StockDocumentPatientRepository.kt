package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient

interface StockDocumentPatientRepository : JpaRepository<StockDocumentPatient, Long> {

    @Query(
        """
        select sdp
        from StockDocumentPatient sdp
        where (coalesce(:#{#search.isActive},null) is null or sdp.isActive = :#{#search.isActive})
    """
    )
    fun search(search: SearchStockDocumentPatientDTO, pageable: Pageable): Page<StockDocumentPatient>
    fun findByIdAndIsActiveTrueAndIsDeletedFalse(
        id: Long
    ): StockDocumentPatient?

    fun findByPsdDetailIdInAndIsActiveTrueAndIsDeletedFalse(
        psdDetailIds: List<Long>
    ): MutableList<StockDocumentPatient>

    @Query(
        """
        select sdp
        from StockDocumentPatient sdp
            join StockDocumentDetail sdd on sdp.psdDetailId = sdd.id
            join StockDocument sd on sdd.psdId = sd.id and sd.id = :psdId
        where sdp.isActive = true and sdp.isDeleted = false
    """
    )
    fun getStockDocumentPatientsByPsdId(psdId: Long): List<StockDocumentPatient>

}