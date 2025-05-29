package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity

interface ExamOverviewReasonRepository : JpaRepository<ExamOverviewReasonEntity, Long> {
    fun findByExamId(examId: Long): List<ExamOverviewReasonEntity>

    @Transactional
    fun deleteByExamId(examId: Long)
}