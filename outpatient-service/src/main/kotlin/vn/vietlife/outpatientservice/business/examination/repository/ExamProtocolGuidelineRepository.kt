package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuideline

interface ExamProtocolGuidelineRepository : JpaRepository<ExamProtocolGuideline, Long> {
    fun findByExamIdAndProtocolId(examId: Long, protocolId: Long): ExamProtocolGuideline?
}