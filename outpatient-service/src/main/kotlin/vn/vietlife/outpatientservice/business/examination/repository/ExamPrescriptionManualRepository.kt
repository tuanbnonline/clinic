package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionManualEntity
import java.util.*

interface ExamPrescriptionManualRepository : JpaRepository<ExamPrescriptionManualEntity, UUID> {
    fun findByExamId(examId: UUID): ExamPrescriptionManualEntity?
}