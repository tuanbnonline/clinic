package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ConclusionPrescriptionDetailProjection
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ConsumablePrescriptionDetailProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionDetailEntity
import java.util.*

interface ExamPrescriptionDetailRepository : JpaRepository<ExamPrescriptionDetailEntity, UUID> {
    @Query(
        """
        SELECT epd.id                  AS id,
                epd.prescription_id    AS prescriptionId,   
               epd.price_type          AS priceType,
               pt.name                 AS priceTypeName,
               epd.item_id             AS itemId,
               p.code                  AS itemCode,
               p.name                  AS itemName,
               p.pharma_class          AS pharmaClass,
               pc.name                 AS pharmaClassName,
               epd.dosage_frequency_id AS dosageFrequencyId,
               epd.qty_per_dosage      AS qtyPerDosage,
               epd.unit_use            AS unitUse,
               epd.morning_dosage_frequency_id AS morningDosageFrequencyId,
               epd.morning_qty_per_dosage AS morningQtyPerDosage,
               epd.noon_dosage_frequency_id AS noonDosageFrequencyId,
               epd.noon_qty_per_dosage AS noonQtyPerDosage,
               epd.evening_dosage_frequency_id AS eveningDosageFrequencyId,
               epd.evening_qty_per_dosage AS eveningQtyPerDosage,
               us.name                 AS unitUseName,
               epd.unit_sell           AS unitSell,
               epd.during_day          AS duringDay,
               epd.total_qty           AS totalQty,
               epd.route_id            AS routeId,
               epd.guide_use_text      AS guideUseText,
               epd.note                AS note,
               epd.batch_number        AS batchNumber,
               psdd.price_cost         AS priceCost,
               psdd.price_sell         AS priceSell,
               psdd.price_purchase     AS pricePurchase,
               psdd.expire_date        AS expireDate,
               psdd.doc_receipt_id     AS docRef,
               psd.date                AS docDate
        FROM hms.exam_prescription_detail epd
                 LEFT JOIN system.sys_pharma p ON epd.item_id = p.id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category us ON epd.unit_use = us.id AND us.is_deleted = false AND us.is_active = true
                 LEFT JOIN system.sys_category pt ON epd.price_type = pt.id AND pt.is_deleted = false AND pt.is_active = true
                 LEFT JOIN hms.pharma_stock_document_detail psdd ON epd.id = psdd.pres_detail_id 
                 LEFT JOIN hms.pharma_stock_document psd ON psdd.doc_receipt_id = psd.id 
                 LEFT JOIN system.sys_pharma_class pc ON p.pharma_class = pc.id AND pc.is_active = true AND p.is_deleted = false
        WHERE epd.prescription_id = :prescriptionId
    """, nativeQuery = true
    )
    fun findPrescriptionConclusions(prescriptionId: UUID): List<ConclusionPrescriptionDetailProjection>

    @Query(
        """
        SELECT epd.id              AS id,
               epd.prescription_id AS prescriptionId,
               epd.item_id         AS itemId,
               p.code              AS itemCode,
               p.name              AS itemName,
               epd.unit_use        AS unitUse,
               us.name             AS unitUseName,
               epd.total_qty       AS totalQty,
               epd.guide_use_text  AS guideUseText,
               epd.note            AS note,
               epd.batch_number    AS batchNumber,
               epd.expire_date     AS expireDate,
               epd.price           AS price,
               epd.total_amount    AS totalAmount,
               epd.is_free         AS isFree
        FROM hms.exam_prescription_detail epd
                 LEFT JOIN system.sys_pharma p ON epd.item_id = p.id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category us ON epd.unit_use = us.id AND us.is_deleted = false AND us.is_active = true
        WHERE epd.prescription_id = :prescriptionId
    """, nativeQuery = true
    )
    fun findPrescriptionConsumables(
        prescriptionId: UUID,
        pageable: Pageable
    ): Page<ConsumablePrescriptionDetailProjection>
}
