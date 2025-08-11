package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity
import java.util.*

interface ExamOverviewReasonRepository : JpaRepository<ExamOverviewReasonEntity, UUID> {
    fun findByExamId(examId: UUID): List<ExamOverviewReasonEntity>

    @Transactional
    fun deleteByExamId(examId: UUID)
}