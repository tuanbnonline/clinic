package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.StockPresDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import java.util.*

interface StockDocumentPatientRepository : JpaRepository<StockDocumentPatient, UUID> {

    @Query(
        """
        select sdp
        from StockDocumentPatient sdp
        where (coalesce(:#{#search.isActive},null) is null or sdp.isActive = :#{#search.isActive})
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
        select p.name as pharmaName,
            sdp.pharma_id as pharmaId,
            sd.storage_out_id as storageOutId,
           c.name as unitName,
           sdp.request_quantity as requestQuantity,
           sdp.quantity as quantity,
           sdp.batch_number as batchNumber,
           sdp.price_sell as priceSell,
           sdp.quantity * sdp.price_sell as price,
           sdp.vat_rate as vatRate,
           sdp.vat_value as vatValue,
           sdp.discount_value as discountValue,
           sdp.total_payment as totalPayment,
           sdp.guide_user_text as guideUserText,
           sdd.total_purchase_value as totalPurchaseValue,
           sdp.morning_dosage_frequency_id as morningDosageFrequencyId,
           sdp.morning_qty_per_dosage as morningQtyPerDosage,
           sdp.noon_dosage_frequency_id as noonDosageFrequencyId,
           sdp.noon_qty_per_dosage as noonQtyPerDosage,
           sdp.evening_dosage_frequency_id as eveningDosageFrequencyId,
           sdp.evening_qty_per_dosage as eveningQtyPerDosage,
           sdp.route_id as routeId,
           sdp.during_day as duringDay,
           sdp.note as note,
           sdp.id as id,
           sdd.id as psdDetailId
        from hms.pharma_stock_document_patient sdp
                 join hms.pharma_stock_document_detail sdd on sdp.psd_detail_id = sdd.id and sdd.is_deleted = false
                 join hms.pharma_stock_document sd on sdd.psd_id = sd.id and sd.id = :psdId
                 left join system.sys_pharma p on p.id = sdp.pharma_id and p.is_deleted = false and p.is_active = true
                 left join system.sys_category c on p.unit_use_id = c.id and c.is_deleted = false and c.is_active = true
        where sdp.is_active = true
          and sdp.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockDocumentPatientsByPsdId(psdId: UUID): List<StockPresDetailItemProjection>


    fun findByPsdDetailIdAndIsActiveTrueAndIsDeletedFalse(psdDetailId: UUID): StockDocumentPatient?
}