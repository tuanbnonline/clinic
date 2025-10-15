package vn.vietlife.outpatientservice.business.examtemplate.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamSpecializedTemplate
import java.util.*

interface ExamSpecializedTemplateRepository : JpaRepository<ExamSpecializedTemplate, UUID> {
    fun deleteAllByExamTemplateId(examTemplateId: UUID)
    fun findAllByExamTemplateId(examTemplateId: UUID): MutableList<ExamSpecializedTemplate>

}