package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionManualDetailEntity
import java.util.*

interface ExamPrescriptionManualDetailRepository : JpaRepository<ExamPrescriptionManualDetailEntity, UUID> {
    fun findByExamId(examId: UUID): List<ExamPrescriptionManualDetailEntity>
}