package vn.vietlife.outpatientservice.business.examtemplate.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamIcdTemplate
import java.util.*

interface ExamIcdTemplateRepository : JpaRepository<ExamIcdTemplate, UUID> {
    fun deleteAllByExamOverviewTemplateId(examOverviewTemplateId: UUID)
    fun findAllByExamOverviewTemplateIdOrderByIsPrimaryDesc(examOverviewTemplateId: UUID): MutableList<ExamIcdTemplate>
}