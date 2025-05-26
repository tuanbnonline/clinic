package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity

interface ExamPrescriptionRepository : JpaRepository<ExamPrescriptionEntity, Long> {
    fun findByExamId(examId: Long): ExamPrescriptionEntity?
}
