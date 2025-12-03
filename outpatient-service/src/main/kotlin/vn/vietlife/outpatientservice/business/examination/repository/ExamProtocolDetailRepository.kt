package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetailEntity
import java.util.*

interface ExamProtocolDetailRepository : JpaRepository<ExamProtocolDetailEntity, UUID> {
    fun findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(examId: UUID, protocolId: UUID): List<ExamProtocolDetailEntity>
}