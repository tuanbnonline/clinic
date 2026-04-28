package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.pharma.PharmaTemplateType
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.PharmaTemplateWithDetails
import vn.vietlife.pharmaservice.business.pharma.dto.response.pharmatemplate.ExportPharmaTemplateResponseDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTemplateProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail
import vn.vietlife.pharmaservice.business.pharma.exception.PharmaTemplateDetailNotFoundException
import vn.vietlife.pharmaservice.business.pharma.exception.PharmaTemplateNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTemplateDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTemplateRepository
import vn.vietlife.sercurity.abac.AllowedIdsHelper
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import vn.vietlife.utils.abac.AbacDataScopeHelper
import vn.vietlife.utils.string.StringFormat
import java.sql.ResultSet
import java.util.*

@Service
class PharmaTemplateService(
    private val pharmaTemplateRepository: PharmaTemplateRepository,
    private val pharmaTemplateDetailRepository: PharmaTemplateDetailRepository,
    private val jdbcStreamingService: JdbcStreamingService
) {
    @Autowired(required = false)
    private var abacDataScopeHelper: AbacDataScopeHelper? = null

    @Autowired(required = false)
    private var allowedIdsHelper: AllowedIdsHelper? = null

    fun searchOutpatientPrescriptionTemplate(
        pharmaTemplateName: String,
        ownerId: UUID?,
        pageable: Pageable
    ): Page<PharmaTemplateProjection> {
        val scopeGroups = abacDataScopeHelper?.getDataScope("PHARMA_TEMPLATE", Action.VIEW)
        val allowedPharmaTemplateIds = allowedIdsHelper?.getAllowedIds("PHARMA_TEMPLATE", scopeGroups)
        return pharmaTemplateRepository.searchPharmaTemplate(
            PharmaTemplateType.OUTPATIENT_PRESCRIPTION,
            StringFormat.addWildcards(pharmaTemplateName),
            ownerId,
            allowedPharmaTemplateIds != null,
            allowedPharmaTemplateIds ?: emptyList(),
            UserStatus.ACTIVE.name,
            pageable
        )
    }

    fun savePharmaTemplate(pharmaTemplate: PharmaTemplate): PharmaTemplate {
        return pharmaTemplateRepository.save(pharmaTemplate)
    }

    fun getPharmaTemplate(pharmaTemplateId: UUID): PharmaTemplate {
        return pharmaTemplateRepository.findById(pharmaTemplateId).orElseThrow {
            PharmaTemplateNotFoundException("pharmaTemplateNotFound", "Pharma Template Not Found")
        }
    }

    fun deletePharmaTemplate(pharmaTemplateId: UUID): PharmaTemplate {
        val pharmaTemplate = pharmaTemplateRepository.findById(pharmaTemplateId).orElseThrow {
            PharmaTemplateNotFoundException("pharmaTemplateNotFound", "Pharma Template Not Found")
        }
        pharmaTemplate.isDeleted = true

        return pharmaTemplateRepository.save(pharmaTemplate)
    }

    fun getPharmaTemplateDetails(pharmaTemplateId: UUID, pageable: Pageable) =
        pharmaTemplateDetailRepository.getPharmaTemplateDetails(pharmaTemplateId, pageable)

    fun savePharmaTemplateDetails(
        pharmaTemplateId: UUID,
        pharmaTemplateDetails: List<PharmaTemplateDetail>
    ): List<PharmaTemplateDetail> {
        val savedPharmaTemplateDetails = pharmaTemplateDetailRepository.findByPharmaTemplateId(pharmaTemplateId)
        savedPharmaTemplateDetails.forEach { it.isDeleted = true }
        pharmaTemplateDetailRepository.saveAll(pharmaTemplateDetails)

        pharmaTemplateDetails.forEach { it.pharmaTemplateId = pharmaTemplateId }

        return pharmaTemplateDetailRepository.saveAll(pharmaTemplateDetails)
    }

    fun savePharmaTemplateDetail(
        pharmaTemplateId: UUID,
        pharmaTemplateDetail: PharmaTemplateDetail
    ): PharmaTemplateDetail {
        return pharmaTemplateDetailRepository.save(pharmaTemplateDetail)
    }

    fun removePharmaTemplateDetail(pharmaTemplateId: UUID, pharmaTemplateDetailId: UUID): PharmaTemplateDetail {
        val pharmaTemplateDetail =
            pharmaTemplateDetailRepository.findByPharmaTemplateIdAndId(pharmaTemplateId, pharmaTemplateDetailId)
                ?: throw PharmaTemplateDetailNotFoundException(
                    "pharmaTemplateDetailNotFound",
                    "Pharma Template Detail Not Found"
                )

        pharmaTemplateDetail.isDeleted = true
        return pharmaTemplateDetailRepository.save(pharmaTemplateDetail)
    }

    fun savePharmaTemplateWithDetails(pharmaTemplateWithDetails: PharmaTemplateWithDetails): PharmaTemplateWithDetails {
        val pharmaTemplate = savePharmaTemplate(pharmaTemplateWithDetails.pharmaTemplate)
        pharmaTemplateWithDetails.details.forEach { it.pharmaTemplateId = pharmaTemplate.id }
        val pharmaTemplateDetails = pharmaTemplateDetailRepository.saveAll(pharmaTemplateWithDetails.details)

        return PharmaTemplateWithDetails(pharmaTemplate, pharmaTemplateDetails)
    }

    fun exportJdbcStreaming(
        response: HttpServletResponse,
        pharmaTemplateName: String,
        ownerId: UUID?,
    ) {
        val scopeGroups = abacDataScopeHelper?.getDataScope("PHARMA_TEMPLATE", Action.VIEW)
        val allowedPharmaTemplateIds = allowedIdsHelper?.getAllowedIds("PHARMA_TEMPLATE", scopeGroups)

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            pharmaTemplateRepository.searchPharmaTemplate(
                PharmaTemplateType.OUTPATIENT_PRESCRIPTION,
                StringFormat.addWildcards(pharmaTemplateName),
                ownerId,
                allowedPharmaTemplateIds != null,
                allowedPharmaTemplateIds ?: emptyList(),
                UserStatus.ACTIVE.name,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "prescription-template-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/prescription-template-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportPharmaTemplateResponseDTO>()

            val sql = pharmaTemplateRepository.buildExportSqlPharmaTemplate(
                PharmaTemplateType.OUTPATIENT_PRESCRIPTION,
                StringFormat.addWildcards(pharmaTemplateName),
                ownerId,
                allowedPharmaTemplateIds != null,
                allowedPharmaTemplateIds ?: emptyList(),
                UserStatus.ACTIVE.name,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportPharmaTemplateResponseDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportPharmaTemplateResponseDTO(
        index: Int,
        rs: ResultSet
    ): ExportPharmaTemplateResponseDTO {

        val createdAt = rs.getTimestamp("createdAt")
        val isPrivate = rs.getBoolean("isPrivate")

        return ExportPharmaTemplateResponseDTO(

            index = index,

            code = rs.getString("code"),

            name = rs.getString("name"),

            type = rs.getString("type"),

            pharmaType = rs.getString("pharmaType"),

            isPrivate = isPrivate,

            privateString = if (isPrivate) "Có" else "Không",

            scope = rs.getString("scope"),

            ownerName = rs.getString("ownerName"),

            specialityName = rs.getString("specialityName"),

            note = rs.getString("note"),

            createdBy = rs.getString("createdBy"),

            createdAtString = DateFormatUtil.formatDateTimeString(createdAt)
        )
    }
}