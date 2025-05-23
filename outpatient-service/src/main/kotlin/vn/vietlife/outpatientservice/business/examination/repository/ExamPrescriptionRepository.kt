package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.IExamPatient
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit

interface ExamPrescriptionRepository : JpaRepository<ExamPrescriptionEntity, Long> {
    fun findByExamId(examId: Long): List<ExamPrescriptionEntity>

    fun findTop1ByExamIdOrderByCreatedAtDesc(examId: Long): ExamPrescriptionEntity
}
