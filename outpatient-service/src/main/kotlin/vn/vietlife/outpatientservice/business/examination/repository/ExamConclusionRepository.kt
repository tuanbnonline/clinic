package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamConclusionEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity

interface ExamConclusionRepository : JpaRepository<ExamConclusionEntity, Long> {
    fun findByExamId(examId: Long): ExamConclusionEntity?
}