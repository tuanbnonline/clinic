package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamConclusionEntity
import java.util.*

interface ExamConclusionRepository : JpaRepository<ExamConclusionEntity, UUID> {
    fun findByExamId(examId: UUID): ExamConclusionEntity?
}