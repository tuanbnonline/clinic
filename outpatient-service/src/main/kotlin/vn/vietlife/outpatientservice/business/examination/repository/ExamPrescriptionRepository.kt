package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.PrescriptionHistoryProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import java.util.*

interface ExamPrescriptionRepository : JpaRepository<ExamPrescriptionEntity, UUID> {
    fun findByExamIdAndType(examId: UUID, type: ExamPrescriptionType): ExamPrescriptionEntity?
    fun findByExamId(examId: UUID): List<ExamPrescriptionEntity>

    @Query(
        """
            SELECT r.site_id              AS siteId,
                   s.name                 AS siteName,
                   r.id                   AS registerId,
                   r.code                 AS registerCode,
                   e.id                   AS examId,
                   e.exam_number          AS examCode,
                   ep.type                AS type,
                   ep.id                  AS prescriptionId,
                   ep.code                AS prescriptionCode,
                   ep.prescription_date   AS prescriptionDate,
                   ep.status              AS prescriptionStatus,
                   e.exam_status          AS examStatus,
                   e.doctor_id            AS doctorId,
                   emp.full_name          AS doctorName,
                   psd.created_at         AS dispensingDate,
                   psd.delivery_person_id AS dispenserId,
                   dp.full_name           AS dispenserName
            FROM hms.exam_prescription ep
                     LEFT JOIN hms.exam e ON e.id = ep.exam_id AND e.is_deleted = false AND e.is_active = true
                     LEFT JOIN hms.register r ON r.id = e.register_id AND r.is_deleted = false AND r.is_active = true
                     LEFT JOIN system.sys_employee emp ON emp.id = e.doctor_id AND emp.is_deleted = false AND emp.is_active = true
                     LEFT JOIN hms.pharma_document_pres pds ON pds.prescription_id = ep.id AND pds.register_id = r.id
                     LEFT JOIN hms.pharma_stock_document psd ON psd.id = pds.psd_id AND psd.is_deleted = false AND psd.is_active = true
                     LEFT JOIN system.sys_site s ON r.site_id = s.id AND s.is_deleted = false AND s.is_active = true
                     LEFT JOIN system.sys_user u ON psd.delivery_person_id = u.id AND u.status = CAST(:userStatus AS system.user_status)
                     LEFT JOIN system.sys_employee dp ON u.employee_id = dp.id AND dp.is_deleted = false AND dp.is_active = true
            WHERE r.patient_id = :patientId
              AND ep.type = CAST(:type AS hms.exam_prescription_type)
            ORDER BY COALESCE(NULLIF(split_part(ep.code, '.', 2), '')::int, 0) DESC,
                     COALESCE(NULLIF(split_part(ep.code, '.', 3), '')::int, 0) DESC
    """, nativeQuery = true
    )
    fun getMedicinePrescriptionHistory(
        patientId: UUID,
        type: String,
        userStatus: String
    ): List<PrescriptionHistoryProjection>


    @Query(
        """
            SELECT r.site_id              AS siteId,
                   s.name                 AS siteName,
                   r.id                   AS registerId,
                   r.code                 AS registerCode,
                   e.id                   AS examId,
                   e.exam_number          AS examCode,
                   ep.type                AS type,
                   ep.id                  AS prescriptionId,
                   ep.code                AS prescriptionCode,
                   ep.prescription_date   AS prescriptionDate,
                   ep.status              AS prescriptionStatus,
                   e.exam_status          AS examStatus,
                   e.doctor_id            AS doctorId,
                   emp.full_name          AS doctorName,
                   psd.created_at         AS dispensingDate,
                   psd.delivery_person_id AS dispenserId,
                   psd.delivery_person    AS dispenserName
            FROM hms.exam_prescription ep
                     LEFT JOIN hms.exam e ON e.id = ep.exam_id AND e.is_deleted = false AND e.is_active = true
                     LEFT JOIN hms.register r ON r.id = e.register_id AND r.is_deleted = false AND r.is_active = true
                     LEFT JOIN system.sys_employee emp ON emp.id = e.doctor_id AND emp.is_deleted = false AND emp.is_active = true
                     LEFT JOIN hms.pharma_document_pres pds ON pds.prescription_id = ep.id AND pds.register_id = r.id
                     LEFT JOIN hms.pharma_stock_document psd ON psd.id = pds.psd_id AND psd.is_deleted = false AND psd.is_active = true
                     LEFT JOIN system.sys_site s ON r.site_id = s.id AND s.is_deleted = false AND s.is_active = true
            WHERE r.patient_id = :patientId
              AND (:storageId is null or ep.storage_id = :storageId)
              AND ep.status = CAST(:status AS hms.exam_prescription_status)
            ORDER BY COALESCE(NULLIF(split_part(ep.code, '.', 2), '')::int, 0) DESC,
                     COALESCE(NULLIF(split_part(ep.code, '.', 3), '')::int, 0) DESC
    """, nativeQuery = true
    )
    fun getPrescriptionNotRelease(
        patientId: UUID,
        storageId: UUID,
        status: String = ExamPrescriptionStatus.PENDING.name,
    ): List<PrescriptionHistoryProjection>

}
