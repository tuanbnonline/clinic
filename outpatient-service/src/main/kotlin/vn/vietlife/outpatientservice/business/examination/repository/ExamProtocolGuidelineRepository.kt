package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuideline
import java.util.*

interface ExamProtocolGuidelineRepository : JpaRepository<ExamProtocolGuideline, UUID> {
    fun findByExamIdAndProtocolId(examId: UUID, protocolId: UUID): ExamProtocolGuideline?
}