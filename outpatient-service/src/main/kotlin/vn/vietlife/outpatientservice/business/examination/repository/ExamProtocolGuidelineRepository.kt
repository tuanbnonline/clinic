package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuidelineEntity
import java.util.*

interface ExamProtocolGuidelineRepository : JpaRepository<ExamProtocolGuidelineEntity, UUID> {
    fun findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(examId: UUID, protocolId: UUID): ExamProtocolGuidelineEntity?
}