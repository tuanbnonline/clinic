package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetail

interface ExamProtocolDetailRepository : JpaRepository<ExamProtocolDetail, Long> {
    fun findByExamIdAndProtocolId(examId: Long, protocolId: Long): List<ExamProtocolDetail>
}