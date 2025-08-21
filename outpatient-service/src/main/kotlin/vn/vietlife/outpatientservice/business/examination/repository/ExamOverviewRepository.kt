package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity
import java.util.*

interface ExamOverviewRepository : JpaRepository<ExamOverviewEntity, UUID> {
    fun findByExamId(examId: UUID): ExamOverviewEntity?
}