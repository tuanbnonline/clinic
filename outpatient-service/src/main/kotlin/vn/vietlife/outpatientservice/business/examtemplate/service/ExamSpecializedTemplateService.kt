package vn.vietlife.outpatientservice.business.examtemplate.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.ExamTemplateRequest
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamSpecializedTemplate
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.exception.ExamTemplateException
import vn.vietlife.outpatientservice.business.examtemplate.repository.ExamSpecializedTemplateRepository
import java.util.*

@Service
@Transactional
class ExamSpecializedTemplateService(
    private val examSpecializedTemplateRepository: ExamSpecializedTemplateRepository,
    private val modelMapper: ModelMapper,
) {
    fun createSpecializedTemplate(
        examTemplate: ExamTemplate,
        request: ExamTemplateRequest,
    ): List<ExamSpecializedTemplate> {
        return request.specialized.items.map {
            examSpecializedTemplateRepository.save(modelMapper.map(it, ExamSpecializedTemplate::class.java).apply {
                examTemplateId = examTemplate.id
            })
        }
    }


    fun updateSpecializedTemplate(
        examTemplate: ExamTemplate,
        request: ExamTemplateRequest,
    ): List<ExamSpecializedTemplate> {

        examTemplate.id?.let { examSpecializedTemplateRepository.deleteAllByExamTemplateId(examTemplateId = it) }
            ?: throw ExamTemplateException("idMustNotBeNull", "Id phiếu khám mẫu không được null")

        return createSpecializedTemplate(examTemplate, request)
    }

    fun getByExamTemplateId(id: UUID): List<ExamSpecializedTemplate> {
        return examSpecializedTemplateRepository.findAllByExamTemplateId(id)

    }


}