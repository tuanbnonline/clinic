package vn.vietlife.outpatientservice.business.examtemplate.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewReasonTpl
import java.util.*

interface ExamOverviewReasonTplRepository : JpaRepository<ExamOverviewReasonTpl, UUID> {
    fun deleteAllByExamOverviewTemplateId(examOverviewTemplateId: UUID)

    fun findByExamOverviewTemplateId(examOverviewTemplateId: UUID): List<ExamOverviewReasonTpl>
}
