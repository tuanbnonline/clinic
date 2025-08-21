package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocol
import java.util.*

interface ExamProtocolRepository : JpaRepository<ExamProtocol, UUID> {
    fun findByRegisterIdAndExamId(registerId: UUID, examId: UUID): ExamProtocol?
}