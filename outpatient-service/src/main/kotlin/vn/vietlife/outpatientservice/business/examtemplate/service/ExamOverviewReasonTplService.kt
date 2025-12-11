package vn.vietlife.outpatientservice.business.examtemplate.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.ExamTemplateGeneralRequest
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewReasonTpl
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewTemplate
import vn.vietlife.outpatientservice.business.examtemplate.repository.ExamOverviewReasonTplRepository
import java.util.*

@Service
@Transactional
class ExamOverviewReasonTplService(
    private val examOverviewReasonTplRepository: ExamOverviewReasonTplRepository,
) {
    fun createWithExamOverviewTemplate(
        examOverviewTemplate: ExamOverviewTemplate,
        examOverviewTemplateRequest: ExamTemplateGeneralRequest,
    ): List<ExamOverviewReasonTpl> {
        val examReasons = examOverviewTemplateRequest.toExamOverviewReasonTpl()
            .onEach { item ->
                item.examOverviewTemplateId = examOverviewTemplate.id
            }

        return examOverviewReasonTplRepository.saveAll(examReasons)
    }

    fun updateWithExamOverviewTemplate(
        examOverviewTemplate: ExamOverviewTemplate,
        examOverviewTemplateRequest: ExamTemplateGeneralRequest,
    ): List<ExamOverviewReasonTpl> {
        examOverviewReasonTplRepository.deleteAllByExamOverviewTemplateId(examOverviewTemplate.id!!)
        return createWithExamOverviewTemplate(examOverviewTemplate, examOverviewTemplateRequest)
    }

    fun getByExamOverviewTemplateId(examOverviewTemplateId: UUID): List<ExamOverviewReasonTpl> {
        return examOverviewReasonTplRepository.findByExamOverviewTemplateId(examOverviewTemplateId)
    }
}