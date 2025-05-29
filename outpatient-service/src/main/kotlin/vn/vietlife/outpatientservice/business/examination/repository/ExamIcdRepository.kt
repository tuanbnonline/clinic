package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity

interface ExamIcdRepository : JpaRepository<ExamIcdEntity, Long> {
    fun findByExamIdAndType(examId: Long, type: ExamIcdType): List<ExamIcdEntity>

    @Transactional
    fun deleteByExamId(examId: Long)
}