package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.dto.response.RegisterExamPatient
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingEntity
import java.util.*

interface ExamNursingRepository : JpaRepository<ExamNursingEntity, UUID> {
    fun findByExamId(examId: UUID): ExamNursingEntity?

    fun findByRegisterIdAndExamIdAndId(registerId: UUID, examId: UUID, id: UUID): ExamNursingEntity?

    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.examination.dto.response.RegisterExamPatient(r, e, p) 
        FROM ExamNursingEntity en
            JOIN RegisterEntity r ON en.registerId = r.id AND r.isActive = true AND r.isDeleted = false 
            JOIN ExamEntity e ON en.examId = e.id AND e.isDeleted = false AND e.isActive = true
            JOIN PatientEntity p ON e.patientId = p.id AND p.isDeleted = false AND p.isActive = true 
        WHERE en.id = :nursingId
    """
    )
    fun findRegisterExamPatientByNursing(nursingId: UUID): RegisterExamPatient
}