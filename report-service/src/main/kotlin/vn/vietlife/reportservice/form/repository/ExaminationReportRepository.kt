package vn.vietlife.reportservice.form.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.form.payload.projection.examination.ExamPrescriptionDetailProjection
import vn.vietlife.reportservice.form.payload.projection.examination.ExamPrescriptionProjection
import vn.vietlife.reportservice.form.payload.projection.examination.RegisterOrderProjection
import vn.vietlife.reportservice.form.payload.projection.examination.RegisterOrderServicesProjection
import vn.vietlife.reportservice.form.payload.projection.examination.RegisterPrescriptionDetailProjection
import vn.vietlife.reportservice.form.payload.projection.examination.RegisterProjection
import java.util.*

@Repository
interface ExaminationReportRepository : JpaRepository<PrintReportEntity, UUID> {
    @Query(
        """
            SELECT ep.code                 AS prescriptionCode,
                   p.code                  AS pid,
                   r.code                  AS registerCode,
                   p.full_name             AS patientFullName,
                   c.name                  AS patientGender,
                   r.age                   AS patientAge,
                   r.full_address          AS patientAddress,
                   ec.definitive_diagnosis AS diagnosis,
                   ep.note                 AS note,
                   ep.created_at           AS orderAt,
                   emp.full_name           AS orderDoctor
            FROM hms.exam_prescription ep
                     LEFT JOIN hms.exam e ON ep.exam_id = e.id
                     LEFT JOIN hms.register r ON e.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_employee emp ON ep.doctor_id = emp.id
            WHERE ep.code = :prescriptionCode
    """, nativeQuery = true
    )
    fun findExamPrescriptionInfo(prescriptionCode: String): ExamPrescriptionProjection

    @Query(
        """
            SELECT p.name             AS pharmaName,
                   c.name             AS unitName,
                   epd.total_qty      AS quantity,
                   epd.guide_use_text AS guide
            FROM hms.exam_prescription_detail epd
                     JOIN hms.exam_prescription ep ON epd.prescription_id = ep.id
                     LEFT JOIN system.sys_pharma p ON epd.item_id = p.id
                     LEFT JOIN system.sys_category c ON epd.unit_use = c.id
            WHERE ep.code = :prescriptionCode
    """, nativeQuery = true
    )
    fun findExamPrescriptionDetail(prescriptionCode: String): List<ExamPrescriptionDetailProjection>

    @Query(
        """
            SELECT p.code                  AS pid,
                   r.code                  AS registerCode,
                   p.full_name             AS patientFullName,
                   c.name                  AS patientGender,
                   r.age                   AS patientAge,
                   r.full_address          AS patientAddress,
                   ec.definitive_diagnosis AS diagnosis
            FROM hms.register r
                     LEFT JOIN hms.exam e ON r.id = e.register_id
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
            WHERE r.code = :registerCode
    """, nativeQuery = true
    )
    fun findRegisterInfo(registerCode: String): RegisterProjection

    @Query(
        """
            SELECT ep.code            AS prescriptionCode,
                   emp.full_name      AS doctorName,
                   ep.note            AS note,
                   p.name             AS pharmaName,
                   c.name             AS unitName,
                   epd.total_qty      AS quantity,
                   epd.guide_use_text AS guide
            FROM hms.exam_prescription_detail epd
                     JOIN hms.exam_prescription ep ON epd.prescription_id = ep.id
                     JOIN hms.exam e on ep.exam_id = e.id
                     JOIN hms.register r ON e.register_id = r.id
                     LEFT JOIN system.sys_pharma p ON epd.item_id = p.id
                     LEFT JOIN system.sys_category c ON epd.unit_use = c.id
                     LEFT JOIN system.sys_employee emp ON ep.doctor_id = emp.id
            WHERE r.code = :registerCode
    """, nativeQuery = true
    )
    fun findRegisterPrescriptionDetail(registerCode: String): List<RegisterPrescriptionDetailProjection>

    @Query(
        """
            SELECT ro.register_order_number AS registerOrderNumber,
                   p.code                   AS pid,
                   r.code                   AS registerCode,
                   p.full_name              AS patientFullName,
                   c.name                   AS patientGender,
                   r.age                    AS patientAge,
                   r.full_address           AS patientAddress,
                   d.name                   AS orderDepartment,
                   ec.definitive_diagnosis  AS diagnosis,
                   r.register_note          AS note,
                   ro.created_at            AS orderAt,
                   emp.full_name            AS orderDoctor
            FROM hms.register_order ro
                     LEFT JOIN hms.register r ON ro.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON ro.exam_id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_department d ON ro.dept_order = d.id
                     LEFT JOIN system.sys_employee emp ON ro.user_order = emp.id
            WHERE ro.register_order_number = :registerOrderNumber
    """, nativeQuery = true
    )
    fun findRegisterOrderInfo(registerOrderNumber: String): RegisterOrderProjection

    @Query(
        """
            SELECT 
                   sg.id       AS serviceGroupId,
                   sg.name     AS serviceGroupName,
                   s.name      AS serviceName,
                   rs.quantity AS quantity,
                   d.name      AS serviceDepartment
            FROM hms.register_service rs
                     LEFT JOIN hms.register_order ro ON rs.register_order_id = ro.id
                     LEFT JOIN system.sys_service_group sg ON ro.service_group_id = sg.id
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id
                     LEFT JOIN system.sys_department d ON rs.dept_service = d.id
            WHERE ro.register_order_number = :registerOrderNumber
    """, nativeQuery = true
    )
    fun findRegisterOrderServices(registerOrderNumber: String): List<RegisterOrderServicesProjection>
}