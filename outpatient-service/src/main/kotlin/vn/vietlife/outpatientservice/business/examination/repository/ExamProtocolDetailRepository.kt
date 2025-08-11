package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetail
import java.util.*

interface ExamProtocolDetailRepository : JpaRepository<ExamProtocolDetail, UUID> {
    fun findByExamIdAndProtocolId(examId: UUID, protocolId: UUID): List<ExamProtocolDetail>
}