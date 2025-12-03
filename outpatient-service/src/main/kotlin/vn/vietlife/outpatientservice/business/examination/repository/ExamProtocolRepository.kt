package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolEntity
import java.util.*

interface ExamProtocolRepository : JpaRepository<ExamProtocolEntity, UUID> {
    fun findByRegisterIdAndExamIdAndIsActiveTrueAndIsDeletedFalse(registerId: UUID, examId: UUID): ExamProtocolEntity?
}