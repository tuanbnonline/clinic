package vn.vietlife.outpatientservice.business.examtemplate.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.ExamTemplateRequest
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.SearchExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.dto.response.ExamTemplateProjection
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.exception.ExamTemplateNotFoundException
import vn.vietlife.outpatientservice.business.examtemplate.repository.ExamTemplateRepository
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class ExamTemplateService(
    private val examTemplateRepository: ExamTemplateRepository,
    private val jpaUtils: JpaUtils,
    private val modelMapper: ModelMapper,
    private val examIcdTemplateService: ExamIcdTemplateService,
    private val examOverviewReasonTplService: ExamOverviewReasonTplService,
    private val examOverviewTemplateService: ExamOverviewTemplateService,
) {
    fun search(searchExamTemplate: SearchExamTemplate, pageable: Pageable): Page<ExamTemplateProjection> {
        return examTemplateRepository.search(searchExamTemplate, pageable)
    }

    fun getById(id: UUID): ExamTemplate {
        return examTemplateRepository.findByIdAndIsDeleted(id) ?: throw ExamTemplateNotFoundException(
            "notFound",
            "Không tìm thấy kết quả mẫu"
        )
    }

    fun createTemplate(request: ExamTemplateRequest): ExamTemplate {
        val entity = modelMapper.map(request, ExamTemplate::class.java).apply {
            code = generateCode()
        }
        examTemplateRepository.save(entity)
        val overview = examOverviewTemplateService.createWithExamTemplate(entity, request.general)

        examIcdTemplateService.createWithExamOverviewTemplate(overview, request.general.icds)
        examOverviewReasonTplService.createWithExamOverviewTemplate(overview, request.general)

        return entity
    }

    fun updateTemplate(id: UUID, request: ExamTemplateRequest): ExamTemplate {
        val oldEntity = getById(id)
        modelMapper.map(request, oldEntity)

        examTemplateRepository.save(oldEntity)
        val overview = examOverviewTemplateService.updateWithExamTemplate(oldEntity, request.general)

        examIcdTemplateService.updateWithExamOverviewTemplate(overview, request.general.icds)
        examOverviewReasonTplService.updateWithExamOverviewTemplate(overview, request.general)
        return oldEntity
    }

    fun deleteTemplate(id: UUID): ExamTemplate {
        return getById(id).apply {
            isDeleted = true
            examTemplateRepository.save(this)
        }
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "KQMKB"
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("exam_template")}".padStart(2, '0')
        return "${fixCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("exam_template")
        }
    }
}