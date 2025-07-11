package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.ExamHistoryProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.register.constants.ExaminationDocType
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.outpatientservice.business.register.dto.response.IExamPatient
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit

interface ExamRepository : JpaRepository<ExamEntity, Long> {
    @Query(
        """
            SELECT 
                    e.id AS examId,
                    e.exam_number AS examNumber,
                    e.patient_id AS patientId,
                    e.service_id serviceId,
                    e.dept_id AS deptId,
                    e.doctor_id AS doctorId,
                    e.protocol_id AS protocolId,
                    e.exam_doc_type AS examDocType,
                    e.exam_date AS examDate,
                    e.exam_time AS examTime,
                    e.exam_status AS examStatus,
                    e.finished_at AS finishedAt,
                    p.full_name AS patientName,
                    p.full_address AS patientAddress,
                    p.gender AS patientGender,
                    gender.name AS patientGenderName,
                    p.year_of_birth AS patientAge,
                    p.date_of_birth AS patientBirth
            FROM hms.his_exam e
                     LEFT JOIN hms.his_register r ON r.id = e.register_id
                     LEFT JOIN hms.his_patient p ON p.id = r.patient_id
                     LEFT JOIN system.sys_category gender ON p.gender = gender.id
            WHERE r.code = :registerCode
        """, nativeQuery = true
    )
    fun findByRegisterCode(registerCode: String): List<IExamPatient>

    @Query(
        """
            SELECT r.id            AS registerId,
                   r.code          AS registerCode,
                   p.id            AS patientId,
                   p.code          AS pid,
                   p.full_name     AS fullName,
                   p.gender        AS genderId,
                   gender.name     AS genderName,
                   p.phone_number  AS phoneNumber,
                   p.full_address  AS address,
                   p.date_of_birth AS dateOfBirth,
                   p.year_of_birth AS yearOfBirth,
                   p.id_num        AS citizenId,
                   r.prioritize    AS priority,
                   r.priority_type AS priorityId,
                   priority.name   AS priorityName,
                   ''              AS diagnosis,
                   0               AS treatmentPlanId,
                   ''              AS treatmentPlanName,
                   r.status        AS examinationStatus,
                   e.service_id    AS serviceId,
                   s.name          AS serviceName,
                   0               AS doctorId,
                   ''              AS doctorName,
                   r.created_at     AS createdAt,
                   r.register_type AS registerType
            FROM hms.his_exam e
                     LEFT JOIN hms.his_register r ON e.register_id = r.id
                     LEFT JOIN hms.his_patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_category gender ON p.gender = gender.id
                     LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
                     LEFT JOIN system.sys_service s ON e.service_id = s.id
                     LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id
                     LEFT JOIN system.sys_category groupType ON sg.type_id = groupType.id
            WHERE groupType.code = :examinationCode
            ORDER BY r.created_at DESC
    """, nativeQuery = true
    )
    fun search(examinationCode: String): List<IOutpatientVisit>

    @Query(
        """
        SELECT r.request_type                 AS medicalTreatmentType,
               c.name                         AS medicalTreatmentName,
               r.site_id                      AS siteId,
               s.name                         AS siteName,
               r.register_date                AS receptionTime,
               r.id                           AS registerId,
               r.code                         AS registerCode,
               e.id                           AS examId,
               e.exam_number                  AS examNumber,
               ep.id                          AS prescriptionId,
               ep.code                        AS prescriptionCode,
               (SELECT STRING_AGG(ei.icd_code, ', ')
                FROM hms.his_exam_icd ei
                WHERE ei.exam_id = e.id
                  AND ei.type = :examIcdType) AS icdCodes,
               e.exam_status                  AS examStatus,
               e.finished_at                  AS finishedAt
        FROM hms.his_register r
                 LEFT JOIN hms.his_exam e ON e.register_id = r.id AND e.patient_id = r.patient_id
                 LEFT JOIN system.sys_category c ON c.id = r.request_type AND c.is_deleted = false AND c.is_active = true
                 LEFT JOIN system.sys_site s ON s.id = r.site_id AND s.is_deleted = false AND s.is_active = true
                 LEFT JOIN hms.his_exam_prescription ep ON ep.exam_id = e.id
        WHERE r.patient_id = :patientId
        ORDER BY
          split_part(e.exam_number, '-', 1) DESC ,
          split_part(e.exam_number, '-', 2)::int DESC 
""", nativeQuery = true
    )
    fun getExamHistory(patientId: Long, examIcdType: ExamIcdType): List<ExamHistoryProjection>

    fun countByRegisterId(registerId: Long): Long

    @Query("""
        SELECT e FROM ExamEntity e WHERE e.registerId = :registerId AND e.examDocType = :primary
    """)
    fun getPrimaryExamByRegister(registerId: Long, primary: ExaminationDocType): ExamEntity?
    fun findAllByRegisterIdAndExamStatus(registerId: Long, examStatus: ExaminationStatus): List<ExamEntity>
}