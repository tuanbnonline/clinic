package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingPrescriptionProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingPrescriptionEntity
import java.util.*

interface ExamNursingPrescriptionRepository : JpaRepository<ExamNursingPrescriptionEntity, UUID> {
    fun findByExamNursingDetailId(examNursingDetailId: UUID): List<ExamNursingPrescriptionEntity>

    @Query(
        """
        SELECT enp.pharma_type  AS pharmaType,
               enp.pharma_id    AS pharmaId,
               p.name           AS pharmaName,
               p.code           AS pharmaCode,
               enp.storage_id   AS storageId,
               enp.unit_id      AS unitId,
               enp.has_fee      AS hasFee,
               enp.quantity     AS quantity,
               enp.batch_number AS batchNumber,
               enp.expire_date  AS expireDate,
               enp.price_type   AS priceType,
               enp.price        AS price,
               enp.total        AS total
        FROM hms.his_exam_nursing_prescription enp
                 LEFT JOIN system.sys_pharma p ON enp.pharma_id = p.id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN hms.storage_stock_quantity ssq ON enp.pharma_id = p.id AND p.is_deleted = false AND p.is_active = true
        WHERE enp.exam_nursing_detail_id = :examNursingDetailId
    """, nativeQuery = true
    )
    fun findByExamNursingDetailIdWithPharma(examNursingDetailId: UUID): List<ExamNursingPrescriptionProjection>
}