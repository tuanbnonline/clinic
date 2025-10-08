package vn.vietlife.outpatientservice.business.examtemplate.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.ExamTemplateGeneralRequest
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewTemplate
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.repository.ExamOverviewTemplateRepository
import java.util.*

@Service
@Transactional
class ExamOverviewTemplateService(
    private val examOverviewTemplateRepository: ExamOverviewTemplateRepository,
) {
    fun createWithExamTemplate(
        examTemplate: ExamTemplate,
        examOverviewTemplateRequest: ExamTemplateGeneralRequest,
    ): ExamOverviewTemplate {
        return examOverviewTemplateRequest.toExamOverviewTemplate()
            .run {
                this.examTemplateId = examTemplate.id
                examOverviewTemplateRepository.save(this)
            }
    }

    fun updateWithExamTemplate(
        examTemplate: ExamTemplate,
        examOverviewTemplateRequest: ExamTemplateGeneralRequest,
    ): ExamOverviewTemplate {
        examOverviewTemplateRepository.deleteAllByExamTemplateId(examTemplate.id!!)
        return createWithExamTemplate(examTemplate, examOverviewTemplateRequest)
    }

    fun getByExamTemplateId(examTemplateId: UUID): ExamOverviewTemplate? {
        return examOverviewTemplateRepository.findFirstByExamTemplateId(examTemplateId)
    }
}