package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocol

interface ExamProtocolRepository : JpaRepository<ExamProtocol, Long> {
    fun findByRegisterIdAndExamId(registerId: Long, examId: Long): ExamProtocol?
}