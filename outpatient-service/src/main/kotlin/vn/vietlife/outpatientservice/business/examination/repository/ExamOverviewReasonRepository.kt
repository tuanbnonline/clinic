package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ExamReasonProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity
import java.util.*

interface ExamOverviewReasonRepository : JpaRepository<ExamOverviewReasonEntity, UUID> {
    @Query("""
        SELECT er.id, er.code, er.name
        FROM system.sys_exam_reason er
                 JOIN hms.exam_overview_reason eor ON er.id = eor.reason_id
        WHERE er.is_deleted = FALSE
          AND er.is_active = TRUE
          AND eor.exam_id = :examId
    """, nativeQuery = true)
    fun findByExamId(examId: UUID): List<ExamReasonProjection>

    @Transactional
    fun deleteByExamId(examId: UUID)
}