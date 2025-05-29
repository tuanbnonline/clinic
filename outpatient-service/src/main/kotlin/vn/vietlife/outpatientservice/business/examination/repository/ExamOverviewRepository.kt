package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity

interface ExamOverviewRepository : JpaRepository<ExamOverviewEntity, Long> {
    fun findByExamId(examId: Long): ExamOverviewEntity?
}