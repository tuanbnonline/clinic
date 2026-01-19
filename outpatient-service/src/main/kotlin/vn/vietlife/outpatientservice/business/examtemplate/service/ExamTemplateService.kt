package vn.vietlife.outpatientservice.business.examtemplate.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamReasonResponse
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.ExamTemplateRequest
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.SearchExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.dto.response.ExamIcdTemplateResponse
import vn.vietlife.outpatientservice.business.examtemplate.dto.response.ExamTemplateProjection
import vn.vietlife.outpatientservice.business.examtemplate.dto.response.ExamTemplateResponse
import vn.vietlife.outpatientservice.business.examtemplate.dto.response.ExamTemplateSpecializedItemResponse
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.exception.ExamTemplateNotFoundException
import vn.vietlife.outpatientservice.business.examtemplate.repository.ExamTemplateRepository
import vn.vietlife.utils.feign.common.AdminClient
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
    private val adminClient: AdminClient,
    private val examSpecializedTemplateService: ExamSpecializedTemplateService,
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

    fun getByIdDetail(id: UUID): ExamTemplateResponse {
        val rs = ExamTemplateResponse()
        getById(id).also {
            modelMapper.map(it, rs)
        }
        val general = examOverviewTemplateService.getByExamTemplateId(id).also {
            modelMapper.map(it, rs.general)
        }
        general?.id?.let { overviewId ->
            examIcdTemplateService.getByExamOverviewTemplateId(overviewId).also {
                rs.general.icds = it.map { icd -> modelMapper.map(icd, ExamIcdTemplateResponse::class.java) }
            }

            examOverviewReasonTplService.getByExamOverviewTemplateId(overviewId).also {
                rs.general.reasonIds = it.mapNotNull { reason -> reason.reasonId }
            }

            val reasonsResponse = adminClient.getActiveCategoryByIds("EXAM_REASON", rs.general.reasonIds)
            if (reasonsResponse.status == 200) {
                rs.general.reasons = (reasonsResponse.data ?: listOf()).map {
                    ExamReasonResponse(it.id!!, it.code, it.name)
                }
            }
        }

        rs.specialized.items = examSpecializedTemplateService.getByExamTemplateId(id).map {
            modelMapper.map(it, ExamTemplateSpecializedItemResponse::class.java)
        }

        return rs
    }

    fun createTemplate(request: ExamTemplateRequest): ExamTemplate {
        val entity = modelMapper.map(request, ExamTemplate::class.java).apply {
            code = generateCode()
        }
        examTemplateRepository.save(entity)
        val overview = examOverviewTemplateService.createWithExamTemplate(entity, request.general)

        examIcdTemplateService.createWithExamOverviewTemplate(overview, request.general.icds ?: listOf())
        examOverviewReasonTplService.createWithExamOverviewTemplate(overview, request.general)
        if (!overview.reasonOther.isNullOrEmpty()) {
            adminClient.saveCommonCategory(
                "EXAM_REASON", mapOf(
                    "name" to overview.reasonOther!!
                )
            )
        }
        examSpecializedTemplateService.createSpecializedTemplate(entity, request)

        return entity
    }

    fun updateTemplate(id: UUID, request: ExamTemplateRequest): ExamTemplate {
        val oldEntity = getById(id)
        modelMapper.map(request, oldEntity)

        examTemplateRepository.save(oldEntity)
        val overview = examOverviewTemplateService.updateWithExamTemplate(oldEntity, request.general)

        examIcdTemplateService.updateWithExamOverviewTemplate(overview, request.general.icds ?: listOf())
        examOverviewReasonTplService.updateWithExamOverviewTemplate(overview, request.general)
        if (!overview.reasonOther.isNullOrEmpty()) {
            adminClient.saveCommonCategory(
                "EXAM_REASON", mapOf(
                    "name" to overview.reasonOther!!
                )
            )
        }
        examSpecializedTemplateService.updateSpecializedTemplate(oldEntity, request)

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

    fun getExaminationTemplates(serviceId: UUID, protocolId: UUID) =
        examTemplateRepository.findByServiceIdAndProtocolIdAndIsDeletedFalseAndIsActiveTrue(serviceId, protocolId)
}