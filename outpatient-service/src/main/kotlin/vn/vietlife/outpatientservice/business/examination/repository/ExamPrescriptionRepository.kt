package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.PrescriptionHistoryProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity

interface ExamPrescriptionRepository : JpaRepository<ExamPrescriptionEntity, Long> {
    @Query("""
        SELECT ep.id
        FROM hms.his_exam_prescription ep
                 JOIN system.sys_pharma_type pt ON ep.pharma_type = pt.id AND pt.is_deleted = false AND pt.is_active = true
        WHERE ep.exam_id = :examId
          AND pt.code = :pharmaTypeCode
    """, nativeQuery = true)
    fun findIdByExamIdAndPharmaType(examId: Long, pharmaTypeCode: String): Long?

    @Query(
        """
        SELECT ''                     AS siteId,
               ''                     AS siteName,
               r.id                   AS registerId,
               r.code                 AS registerCode,
               e.id                   AS examId,
               e.exam_number          AS examCode,
               ep.pharma_type         AS pharmaType,
               pt.name                AS pharmaTypeName,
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
        FROM hms.his_exam_prescription ep
                 LEFT JOIN hms.his_exam e ON e.id = ep.exam_id
                 LEFT JOIN hms.his_register r ON r.id = e.register_id
                 LEFT JOIN system.sys_pharma_type pt ON pt.id = ep.pharma_type
                 LEFT JOIN system.sys_employee emp ON emp.id = e.doctor_id
                 LEFT JOIN hms.pharma_document_pres pds ON pds.prescription_id = ep.id AND pds.register_id = r.id
                 LEFT JOIN hms.pharma_stock_document psd ON psd.id = pds.psd_id
        WHERE r.patient_id = :patientId
        ORDER BY 
            split_part(ep.code, '.', 2)::int DESC ,
            split_part(ep.code, '.', 3)::int DESC 
    """, nativeQuery = true
    )
    fun getPrescriptionHistory(patientId: Long): List<PrescriptionHistoryProjection>


    @Query(
        """
        SELECT ''                     AS siteId,
               ''                     AS siteName,
               r.id                   AS registerId,
               r.code                 AS registerCode,
               e.id                   AS examId,
               e.exam_number          AS examCode,
               ep.pharma_type         AS pharmaType,
               pt.name                AS pharmaTypeName,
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
        FROM hms.his_exam_prescription ep
                 LEFT JOIN hms.his_exam e ON e.id = ep.exam_id
                 LEFT JOIN hms.his_register r ON r.id = e.register_id
                 LEFT JOIN system.sys_pharma_type pt ON pt.id = ep.pharma_type
                 LEFT JOIN system.sys_employee emp ON emp.id = e.doctor_id
                 LEFT JOIN hms.pharma_document_pres pds ON pds.prescription_id = ep.id AND pds.register_id = r.id
                 LEFT JOIN hms.pharma_stock_document psd ON psd.id = pds.psd_id
        WHERE r.patient_id = :patientId
        and (coalesce(:storageId,null) is null or ep.storage_id = :storageId)
        and ep.status = :status
        ORDER BY 
            split_part(ep.code, '.', 2)::int DESC ,
            split_part(ep.code, '.', 3)::int DESC 
    """, nativeQuery = true
    )
    fun getPrescriptionNotRelease(
        patientId: Long,
        storageId: Long,
        status: ExamPrescriptionStatus = ExamPrescriptionStatus.PENDING,
    ): List<PrescriptionHistoryProjection>

}
