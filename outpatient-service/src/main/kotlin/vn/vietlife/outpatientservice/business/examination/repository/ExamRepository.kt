package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.IExamPatient
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity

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
}