package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockPres.StockPresDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import java.util.*

interface StockDocumentPatientRepository : JpaRepository<StockDocumentPatient, UUID> {

    @Query(
        """
        SELECT sdp
        FROM StockDocumentPatient sdp
        WHERE (COALESCE(:#{#search.isActive}, NULL) IS NULL OR sdp.isActive = :#{#search.isActive})
    """
    )
    fun search(search: SearchStockDocumentPatientDTO, pageable: Pageable): Page<StockDocumentPatient>
    fun findByIdAndIsActiveTrueAndIsDeletedFalse(
        id: UUID
    ): StockDocumentPatient?

    fun findByPsdDetailIdInAndIsActiveTrueAndIsDeletedFalse(
        psdDetailIds: List<UUID>
    ): MutableList<StockDocumentPatient>

    @Query(
        """
        SELECT p.name AS pharmaName,
            sdp.pharma_id AS pharmaId,
            sd.storage_out_id AS storageOutId,
           c.name AS unitName,
           sdp.request_quantity AS requestQuantity,
           sdp.quantity AS quantity,
           sdp.batch_number AS batchNumber,
          sdp.price_sell AS priceSell,
           sdp.quantity * sdp.price_sell AS price,
           sdp.vat_rate AS vatRate,
           sdp.vat_value AS vatValue,
           sdp.discount_value AS discountValue,
           sdp.total_payment AS totalPayment,
           sdp.guide_user_text AS guideUserText
        FROM hms.pharma_stock_document_patient sdp
                 JOIN hms.pharma_stock_document_detail sdd ON sdp.psd_detail_id = sdd.id
                 JOIN hms.pharma_stock_document sd ON sdd.psd_id = sd.id AND sd.id = :psdId
                 LEFT JOIN system.sys_pharma p ON p.id = sdp.pharma_id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category c ON p.unit_use_id = c.id AND c.is_deleted = false AND c.is_active = true
        WHERE sdp.is_active = true
          AND sdp.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockDocumentPatientsByPsdId(psdId: UUID): List<StockPresDetailItemProjection>

}