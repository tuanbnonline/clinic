package vn.vietlife.reportservice.form.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.form.payload.RegisterOrderPrintRequest
import vn.vietlife.reportservice.form.payload.projection.examination.*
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
                   p.date_of_birth         AS patientBirthDate,
                   (SELECT DISTINCT ON (vg.register_id) vg.weight
                    FROM hms.vital_sign vg
                    WHERE vg.register_id = r.id
                      AND vg.is_active = TRUE
                      AND vg.is_deleted = FALSE
                    ORDER BY vg.register_id, vg.version DESC) AS patientWeight,
                    (SELECT string_agg(ei.icd_code || ' - ' || ei.icd_content, '; ')
                        FROM hms.exam_icd ei
                        WHERE ei.exam_id = e.id
                    ) AS icds,
                    (SELECT string_agg(ei.icd_code || ' - ' || ei.icd_content, '; ')
                        FROM hms.exam_icd ei
                        WHERE ei.exam_id = e.id AND ei.type = CAST('DEFINITIVE' AS hms.exam_icd_type) AND ei.is_primary = true
                    ) AS icdsIsPrimary,
                   r.full_address          AS patientAddress,
                   ec.definitive_diagnosis AS diagnosis,
                   ep.note                 AS note,
                   ep.prescription_date    AS fromDate,
ep.prescription_date
    + (
        COALESCE(
            (SELECT MAX(epd.during_day)
             FROM hms.exam_prescription_detail epd
             WHERE epd.prescription_id = ep.id),
            0
        ) * INTERVAL '1 day'
      ) AS toDate,
                   emp.full_name           AS orderDoctor
            FROM hms.exam_prescription ep
                     LEFT JOIN hms.exam e ON ep.exam_id = e.id
                     LEFT JOIN hms.register r ON e.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_employee emp ON ep.doctor_id = emp.id
            WHERE ep.code = :prescriptionCode AND ep.is_active = TRUE AND ep.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun findExamPrescriptionInfo(prescriptionCode: String): ExamPrescriptionProjection

    @Query(
        """
            SELECT p.name             AS pharmaName,
                   c.name             AS unitName,
                   epd.total_qty      AS quantity,
                   epd.guide_use_text AS guide,
                   pc.code            AS pharmaClassCode     
            FROM hms.exam_prescription_detail epd
                     JOIN hms.exam_prescription ep ON epd.prescription_id = ep.id
                     LEFT JOIN system.sys_pharma p ON epd.item_id = p.id
                     LEFT JOIN system.sys_category c ON epd.unit_use = c.id
                     LEFT JOIN system.sys_pharma_class pc ON p.pharma_class = pc.id
            WHERE ep.code = :prescriptionCode
    """, nativeQuery = true
    )
    fun findExamPrescriptionDetail(prescriptionCode: String): List<ExamPrescriptionDetailProjection>

    @Query(
        """
            SELECT DISTINCT p.code                  AS pid,
                   r.code                  AS registerCode,
                   p.full_name             AS patientFullName,
                   c.name                  AS patientGender,
                   r.age                   AS patientAge,
                   r.full_address          AS patientAddress,
                   ec.definitive_diagnosis AS diagnosis
            FROM hms.register r
                     LEFT JOIN hms.exam e ON r.id = e.register_id AND e.exam_doc_type = cast(:#{#examDocType.name} as hms.examination_doc_type)
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
            WHERE r.code = :registerCode
    """, nativeQuery = true
    )
    fun findRegisterInfo(
        registerCode: String,
        examDocType: ExaminationDocType = ExaminationDocType.PRIMARY,
    ): RegisterProjection?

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
            SELECT 
                p.code                            AS pid,
                r.code                            AS registerCode,
                p.full_name                       AS patientFullName,
                p.date_of_birth                   AS patientBirthDate,
                c.name                            AS patientGender,
                r.full_address                    AS patientAddress,
                s.name                            AS serviceName,
                emp.full_name                     AS doctorName,
                e.exam_date                       AS examDate,
                pr.full_name                      AS relativeFullName,
                pr.phone_number                   AS relativePhoneNumber,
                eo.present_illness_history        AS presentIllnessHistory,
                eo.past_medical_history           AS pastMedicalHistory,
                'Summary of Paraclinical Results' AS paraclinicalResults,
                eo.comp_physical_exam             AS compPhysicalExam,
                eo.systemic_examination           AS systemicExamination,
                icd.icd_summary                   AS icdSummary,
                ec.treatment_conclusion           AS treatmentConclusion,
                ec.treatment_consultation         AS treatmentConsultation,
                ec.treatment_plan                 AS treatmentPlan,
                ec.appointment_date               AS appointmentDate,
                e.finished_at                     AS examFinishedAt,
                p.phone_number                    AS patientPhoneNumber,
                e.id                              AS examId,
                sys_exam_reason.name              AS reasonName,
                vs. pulse                         as pulse,
                vs. body_temp                     as bodyTemp,
                vs. blood_pressure                as bloodPressure,
                vs. respiratory_rate              as respiratoryRate,
                vs. weight                        as weight
            FROM hms.exam e
            LEFT JOIN hms.register r ON e.register_id = r.id
            LEFT JOIN hms.patient_relatives pr ON r.relative_id = pr.id
            LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
            LEFT JOIN hms.exam_overview eo ON e.id = eo.exam_id
            LEFT JOIN hms.patient p ON r.patient_id = p.id
            LEFT JOIN system.sys_category c ON p.gender = c.id
            LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id
            LEFT JOIN system.sys_service s ON e.service_id = s.id
            LEFT JOIN hms.exam_overview_reason ON e.id = exam_overview_reason.exam_id
            LEFT JOIN system.sys_exam_reason ON sys_exam_reason.id = exam_overview_reason.reason_id
            
            LEFT JOIN (
                SELECT DISTINCT ON (vs.register_id)
                       vs.*
                FROM hms.vital_sign vs
                ORDER BY vs.register_id, vs.version DESC
            ) vs ON vs.register_id = r.id
            
            LEFT JOIN (
                SELECT
                    ei.exam_id,
                    string_agg(
                        concat_ws(' - ', ei.icd_code, ei.icd_content),
                        '; '
                        ORDER BY icd_code
                    ) AS icd_summary
                FROM hms.exam_icd ei
                 WHERE ei.type = CAST(:examIcdType AS hms.exam_icd_type) 
                GROUP BY exam_id
            ) icd ON icd.exam_id = e.id
            WHERE e.exam_number = :examNumber      
    """, nativeQuery = true
    )
//    COALESCE(
//    (SELECT array_remove(array_agg(er.name), NULL)
//    FROM system.sys_exam_reason er
//    LEFT JOIN hms.exam_overview_reason eor ON e.id = eor.exam_id
//    WHERE eor.reason_id = er.id),
//    ARRAY[]::text[]
//    ) AS examReasons,
//    eo.reason_other                   AS examOtherReason,
    fun findSpecialistExaminationResult(
        examNumber: String,
        examIcdType: String = ExamIcdType.DEFINITIVE.name
    ): SpecialistExaminationResultProjection

    @Query(
        """
            SELECT p.code                        AS pid,
                   r.code                        AS registerCode,
                   p.full_name                   AS patientFullName,
                   p.date_of_birth               AS patientBirthDate,
                   c.name                        AS patientGender,
                   r.full_address                AS patientAddress,
                   s.name                        AS serviceName,
                   emp.full_name                 AS doctorName,
                   ei.icd_code                   AS icdCode,
                   ei.icd_content                AS icdContent,
                   ec.treatment_conclusion       AS treatmentConclusion,
                   ec.treatment_consultation     AS treatmentConsultation,
                   ec.treatment_plan             AS treatmentPlan,
                   ec.appointment_date           AS appointmentDate,
                   e.finished_at                 AS examFinishedAt
            FROM hms.exam e
                     LEFT JOIN hms.register r ON e.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.exam_overview eo ON e.id = eo.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id
                     LEFT JOIN system.sys_service s ON e.service_id = s.id
                     LEFT JOIN hms.exam_icd ei ON e.id = ei.exam_id AND ei.type = CAST(:examIcdType AS hms.exam_icd_type) AND ei.is_primary = TRUE
            WHERE e.exam_number = :examNumber     
    """, nativeQuery = true
    )
//    (SELECT concat_ws(', ', string_agg(er.name, ', '), eo.reason_other)
//    FROM system.sys_exam_reason er
//    LEFT JOIN hms.exam_overview_reason eor ON e.id = eor.exam_id
//    WHERE eor.reason_id = er.id) AS examReasons,
    fun findExaminationResult(
        examNumber: String,
        examIcdType: String = ExamIcdType.DEFINITIVE.name
    ): ExaminationResultProjection

    @Query(
        """
        SELECT s.name
        FROM hms.register_service rs
                 JOIN hms.exam e on e.id = rs.exam_id
                 LEFT JOIN system.sys_service s ON rs.service_id = s.id
        WHERE e.exam_number = :examNumber
    """, nativeQuery = true
    )
    fun findExamServices(examNumber: String): List<String>

    @Query(
        """
SELECT p.name             AS pharmaName,
       c.name             AS unitName,
       epd.total_qty      AS quantity,
       epd.guide_use_text AS guide
FROM hms.exam_prescription_detail epd
         JOIN hms.exam_prescription ep ON epd.prescription_id = ep.id
         JOIN hms.exam e ON ep.exam_id = e.id
         LEFT JOIN system.sys_pharma p ON epd.item_id = p.id
         LEFT JOIN system.sys_category c ON epd.unit_use = c.id
WHERE e.exam_number = :examNumber        
    """, nativeQuery = true
    )
    fun findExamPrescriptionDetailByExam(examNumber: String): List<ExamPrescriptionDetailProjection>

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
                   emp.full_name            AS orderDoctor,
                   e.exam_doc_type          AS examDocType,
                   eo.preliminary_diagnosis AS preliminaryDiagnosis
            FROM hms.register_order ro
                     LEFT JOIN hms.register r ON ro.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON ro.exam_id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_department d ON ro.dept_order = d.id
                     LEFT JOIN system.sys_employee emp ON ro.user_order = emp.id
                     LEFT JOIN hms.exam e ON ro.exam_id = e.id
                     LEFT JOIN hms.exam_overview eo ON ro.exam_id = eo.exam_id
            WHERE ro.register_order_number = :registerOrderNumber
    """, nativeQuery = true
    )
    fun findRegisterOrderInfo(registerOrderNumber: String): RegisterOrderProjection?

    @Query(
        """
            SELECT 
                   sg.id       AS serviceGroupId,
                   sg.name     AS serviceGroupName,
                   s.name      AS serviceName,
                   rs.quantity AS quantity,
                   CASE
                       WHEN rs.is_combo = TRUE THEN rs.combo_price
                       WHEN rs.is_combo = FALSE THEN rs.price
                       END                  AS price,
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

    @Query(
        """
            SELECT ''                 AS prescriptionCode,
                   p.code                  AS pid,
                   r.code                  AS registerCode,
                   p.full_name             AS patientFullName,
                   c.name                  AS patientGender,
                   r.age                   AS patientAge,
                   r.full_address          AS patientAddress,
                   ec.definitive_diagnosis AS diagnosis,
                   epm.note                 AS note,
                   epm.created_at           AS orderAt,
                   emp.full_name           AS orderDoctor
            FROM hms.exam_prescription_manual epm
                     LEFT JOIN hms.exam e ON epm.exam_id = e.id
                     LEFT JOIN hms.register r ON e.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_employee emp ON epm.doctor_id = emp.id
            WHERE e.id = :examId
    """, nativeQuery = true
    )
    fun findRegisterPrescriptionManual(examId: UUID): ExamPrescriptionProjection?

    @Query(
        """
            SELECT epmd.pharma_name    AS pharmaName,
                   c.name              AS unitName,
                   epmd.total_qty      AS quantity,
                   epmd.guide_use_text AS guide
            FROM hms.exam_prescription_manual_detail epmd
                     LEFT JOIN system.sys_category c ON epmd.unit_use = c.id
            WHERE epmd.exam_id = :examId
    """, nativeQuery = true
    )
    fun findExamPrescriptionManualDetail(examId: UUID): List<ExamPrescriptionDetailProjection>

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
                   emp.full_name           AS orderDoctor,
                    (SELECT string_agg(ei.icd_code || ' - ' || ei.icd_content, '; ')
                        FROM hms.exam_icd ei
                        WHERE ei.exam_id = e.id AND ei.type = CAST('DEFINITIVE' AS hms.exam_icd_type) AND ei.is_primary = true
                    ) AS icdsIsPrimary
            FROM hms.exam_prescription ep
                     LEFT JOIN hms.exam e ON ep.exam_id = e.id
                     LEFT JOIN hms.register r ON e.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_employee emp ON ep.doctor_id = emp.id
            WHERE e.exam_number = :examCode AND ep.type = CAST(:examPrescriptionType AS hms.exam_prescription_type)
    """, nativeQuery = true
    )
    fun findPrescriptionInfo(
        examCode: String,
        examPrescriptionType: String = ExamPrescriptionType.MEDICINE.name
    ): ExamPrescriptionProjection?

    @Query(
        """
            SELECT 
                    COALESCE(
                        CONCAT_WS(
                            ' ',
                            p.name,
                            CASE
                                WHEN active_ingredient.name IS NULL AND p.strength IS NULL THEN NULL
                                ELSE CONCAT(
                                    '(',
                                    CONCAT_WS(' ', active_ingredient.name, p.strength),
                                    ')'
                                )
                            END
                        ),
                        ''
                    )                 AS pharmaName,
                   c.name             AS unitName,
                   epd.total_qty      AS quantity,
                   epd.guide_use_text AS guide,
                   pc.code            AS pharmaClassCode
            FROM hms.exam_prescription_detail epd
                     JOIN hms.exam_prescription ep ON epd.prescription_id = ep.id
                     LEFT JOIN hms.exam e ON ep.exam_id = e.id
                     LEFT JOIN system.sys_pharma p ON epd.item_id = p.id
                     LEFT JOIN system.sys_category c ON epd.unit_use = c.id
                     LEFT JOIN system.sys_pharma_class pc ON p.pharma_class = pc.id
                     LEFT JOIN (
                            SELECT DISTINCT ON (medicine_id) *
                                FROM system.sys_med_active_ingredient
                                WHERE major = true
                            ) med_active_ingredient ON med_active_ingredient.medicine_id = p.id

                     LEFT JOIN system.sys_active_ingredient active_ingredient
                            ON active_ingredient.id = med_active_ingredient.active_ingredient
            WHERE e.exam_number = :examCode
    """, nativeQuery = true
    )
    fun findPrescriptionDetail(examCode: String): List<ExamPrescriptionDetailProjection>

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
                   emp.full_name            AS orderDoctor,
                   e.exam_doc_type          AS examDocType,
                   eo.preliminary_diagnosis AS preliminaryDiagnosis
            FROM hms.register_order ro
                     LEFT JOIN hms.register r ON ro.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON ro.exam_id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_department d ON ro.dept_order = d.id
                     LEFT JOIN system.sys_employee emp ON ro.user_order = emp.id
                     LEFT JOIN hms.exam e ON ro.exam_id = e.id
                     LEFT JOIN hms.exam_overview eo ON ro.exam_id = eo.exam_id
            WHERE ro.register_order_number IN (:#{#request.registerOrderNumbers})
            AND ro.is_deleted = false AND ro.is_active = true
    """, nativeQuery = true
    )
    fun findRegisterOrderSummary(
        @Param("request")
        request: RegisterOrderPrintRequest
    ): List<RegisterOrderProjection>

    @Query(
        """
            SELECT 
                   sg.id       AS serviceGroupId,
                   sg.name     AS serviceGroupName,
                   s.name      AS serviceName,
                   rs.quantity AS quantity,
                   d.name      AS serviceDepartment,
                   ro.register_order_number as registerOrderNumber
            FROM hms.register_service rs
                     LEFT JOIN hms.register_order ro ON rs.register_order_id = ro.id
                     LEFT JOIN system.sys_service_group sg ON ro.service_group_id = sg.id
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id
                     LEFT JOIN system.sys_department d ON rs.dept_service = d.id
            WHERE ro.register_order_number IN (:#{#request.registerOrderNumbers})
            AND ro.is_deleted = false AND ro.is_active = true
    """, nativeQuery = true
    )
    fun findRegisterOrderServicesSummary(
        @Param("request")
        request: RegisterOrderPrintRequest
    ): List<RegisterOrderServicesProjection>

    @Query(
        """
            SELECT DISTINCT ON (ei.icd_code)
                p.full_name               AS PATIENT_FULL_NAME,
                c.name                    AS PATIENT_GENDER,
                p.date_of_birth           AS PATIENT_DATE_OF_BIRTH,
                r.full_address            AS PATIENT_ADDRESS,
                e.exam_date               AS EXAM_DATE,
                ec.definitive_diagnosis   AS DIAGNOSIS,
                ei.icd_code               AS ICD_CODE,
                ei.icd_content            AS ICD_CONTENT,
                ec.appointment_date       AS APPOINTMENT_DATE
            
            FROM hms.exam e
            LEFT JOIN hms.exam_icd ei ON ei.exam_id = e.id
            LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
            LEFT JOIN hms.register r ON r.id = e.register_id
            LEFT JOIN hms.patient p ON r.patient_id = p.id
            LEFT JOIN system.sys_category c ON p.gender = c.id
            WHERE e.id = :examId
              AND e.is_deleted = false
              AND e.is_active = true
    """, nativeQuery = true
    )
    fun exportRegisterOrderFollowUpAppointment(examId: UUID): List<ExamPrescriptionProjection>

    @Query(
        """
            SELECT p.full_name              AS patientFullName,
                   c.name                   AS patientGender,
                   r.age                    AS patientAge,
                   r.full_address           AS patientAddress,
                   ec.definitive_diagnosis  AS diagnosis,
                   e.last_updated_at        AS examAt,
                   emp.full_name            AS examDoctor,
                   f.name                   AS hospitalName           
            FROM hms.exam e
                     LEFT JOIN hms.register r ON e.register_id = r.id AND r.is_active = TRUE AND e.is_deleted = FALSE
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id AND p.is_deleted = FALSE AND p.is_active = TRUE
                     LEFT JOIN system.sys_site s ON r.site_id = s.id AND s.is_deleted = FALSE AND s.is_active = TRUE
                     LEFT JOIN system.sys_category c ON p.gender = c.id AND c.is_deleted = FALSE AND c.is_active = TRUE
                     LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = FALSE AND emp.is_active = TRUE
                     LEFT JOIN system.sys_facility f ON ec.hospital_id = f.id AND f.is_active = TRUE AND f.is_deleted = FALSE
            WHERE e.exam_number = :examNumber
    """, nativeQuery = true
    )
    fun findReferralHospitalization(examNumber: String): ReferralHospitalizationProjection

    @Query(
        """
        select e.exam_number
        from hms.exam e
            left join hms.register r on r.id = e.register_id and r.is_deleted = false and r.is_active = true 
        where r.id = :registerId
        and r.is_deleted = false
        and r.is_active = true
    """, nativeQuery = true
    )
    fun findExamNumberByRegisterId(registerId: UUID): List<String>

    @Query(
        """
         SELECT e.*, 'EXAMINATION' AS type 
        FROM hms.exam e
                 JOIN hms.register r ON e.register_id = r.id
        WHERE r.code = :registerCode AND e.exam_doc_type = CAST(:examDocType AS hms.examination_doc_type)
    """, nativeQuery = true
    )
    fun findPrimaryExamByRegisterCode(registerCode: String, examDocType: String): List<Map<String, Any?>>

    @Query(
        """
        SELECT e.*, 'EXAMINATION' AS type 
        FROM hms.exam e
                 JOIN hms.register r ON e.register_id = r.id
                 JOIN hms.exam_prescription ep ON e.id = ep.exam_id
        WHERE ep.code = :prescriptionCode AND e.exam_doc_type = CAST(:examDocType AS hms.examination_doc_type)
    """, nativeQuery = true
    )
    fun findPrimaryExamByPrescriptionCode(prescriptionCode: String, examDocType: String): List<Map<String, Any?>>

    @Query(
        """
        SELECT e.*, 'EXAMINATION' AS type FROM hms.exam e
        WHERE e.id = :examId AND e.exam_doc_type = CAST(:examDocType AS hms.examination_doc_type)
    """, nativeQuery = true
    )
    fun findPrimaryExamById(examId: UUID, examDocType: String): List<Map<String, Any?>>

    @Query(
        """
        SELECT e.*, 'EXAMINATION' AS type FROM hms.exam e
        WHERE e.exam_number = :examNumber AND e.exam_doc_type = CAST(:examDocType AS hms.examination_doc_type)
    """, nativeQuery = true
    )
    fun findPrimaryExamByCode(examNumber: String, examDocType: String): List<Map<String, Any?>>
}