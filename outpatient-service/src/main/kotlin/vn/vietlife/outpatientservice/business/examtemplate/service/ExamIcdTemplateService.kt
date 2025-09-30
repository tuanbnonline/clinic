package vn.vietlife.outpatientservice.business.examtemplate.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.ExamIcdTemplateRequest
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamIcdTemplate
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewTemplate
import vn.vietlife.outpatientservice.business.examtemplate.repository.ExamIcdTemplateRepository
import java.util.*

@Service
@Transactional
class ExamIcdTemplateService(
    private val examIcdTemplateRepository: ExamIcdTemplateRepository,
) {
    fun createWithExamOverviewTemplate(
        examOverviewTemplate: ExamOverviewTemplate,
        listExamIcdTemplateRequest: List<ExamIcdTemplateRequest>,
    ): MutableList<ExamIcdTemplate> {
        return listExamIcdTemplateRequest.map {
            it.toExamIcdTemplate().apply {
                examOverviewTemplateId = examOverviewTemplate.id
            }
        }.run {
            examIcdTemplateRepository.saveAll(this)
        }
    }

    fun updateWithExamOverviewTemplate(
        examOverviewTemplate: ExamOverviewTemplate,
        listExamIcdTemplateRequest: List<ExamIcdTemplateRequest>,
    ): MutableList<ExamIcdTemplate> {
        examIcdTemplateRepository.deleteAllByExamOverviewTemplateId(examOverviewTemplate.id!!)
        return createWithExamOverviewTemplate(examOverviewTemplate, listExamIcdTemplateRequest)
    }

    fun getByExamOverviewTemplateId(examOverviewTemplateId: UUID): List<ExamIcdTemplate> {
        return examIcdTemplateRepository.findAllByExamOverviewTemplateId(examOverviewTemplateId)
    }

}