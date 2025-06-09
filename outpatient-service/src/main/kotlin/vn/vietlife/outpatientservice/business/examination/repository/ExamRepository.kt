package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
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
                   r.create_at     AS createdAt,
                   r.register_type AS registerType
            FROM hms.his_exam e
                     LEFT JOIN hms.his_register r ON e.register_id = r.id
                     LEFT JOIN hms.his_patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_category gender ON p.gender = gender.id
                     LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
                     LEFT JOIN system.sys_service s ON e.service_id = s.id
                     LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id
            WHERE sg.code = 'KB'
            ORDER BY r.create_at DESC
    """, nativeQuery = true
    )
    fun search(): List<IOutpatientVisit>
}