package vn.vietlife.outpatientservice.business.examtemplate.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewTemplate
import java.util.*

interface ExamOverviewTemplateRepository : JpaRepository<ExamOverviewTemplate, UUID> {
    fun findFirstByExamTemplateId(examTemplateId: UUID): ExamOverviewTemplate?
    fun deleteAllByExamTemplateId(examTemplateId: UUID)
}