package vn.vietlife.customerservice.business.pricePolicy.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.constant.Scope
import vn.vietlife.customerservice.business.pricePolicy.dto.request.PricePolicyGeneralRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.response.ExportPricePolicyResponseDTO
import vn.vietlife.customerservice.business.pricePolicy.dto.response.PricePolicyProjection
import vn.vietlife.customerservice.business.pricePolicy.entity.PricePolicy
import vn.vietlife.customerservice.business.pricePolicy.exception.PricePolicyNotFoundException
import vn.vietlife.customerservice.business.pricePolicy.repository.PricePolicyRepository
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import java.sql.ResultSet
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class PricePolicyService(
    private val pricePolicyRepository: PricePolicyRepository,
    private val jdbcStreamingService: JdbcStreamingService,
    private val modelMapper: ModelMapper,
) {
    fun getPricePolicyByIdDetail(id: UUID) {

    }

    fun getById(id: UUID): PricePolicy {
        return pricePolicyRepository.findByIdAndIsDeleted(id)
            ?: throw PricePolicyNotFoundException("notFound", "Không tìm thấy chính sách giá")
    }

    fun createPricePolicy(request: PricePolicyGeneralRequest): PricePolicy {
        return pricePolicyRepository.save(modelMapper.map(request, PricePolicy::class.java))
    }

    fun updatePricePolicy(id: UUID, request: PricePolicyGeneralRequest): PricePolicy {
        val oldEntity = getById(id)
        val newEntity = modelMapper.map(request, PricePolicy::class.java)
        if (oldEntity.isActive == true && newEntity.isActive == false) {
            newEntity.expireDate = LocalDate.now()
        }
        return pricePolicyRepository.save(newEntity)
    }

    fun deletePricePolicy(id: UUID): PricePolicy {
        return getById(id).apply {
            isDeleted = true
            pricePolicyRepository.save(this)
        }
    }

    fun search(search: SearchPricePolicyRequest, pageable: Pageable): Page<PricePolicyProjection> {
        return pricePolicyRepository.search(search, pageable)
    }

    fun exportJdbcStreaming(
        response: HttpServletResponse,
        searchModel: SearchPricePolicyRequest
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            pricePolicyRepository.search(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "price-policy-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/price-policy-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()

            val sql = pricePolicyRepository.buildExportSqlPricePolicy(
                searchModel,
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
                    mapper = { index, rs -> mapToExportPricePolicyResponseDTO(index, rs) }
                ) { dto ->
                    ctx.fillRows(listOf(dto))
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportPricePolicyResponseDTO(
        index: Int,
        rs: ResultSet
    ): ExportPricePolicyResponseDTO {

        val effectiveDate = rs.getDate("effectiveDate")?.toLocalDate()
        val expireDate = rs.getDate("expireDate")?.toLocalDate()

        val maxLimitOutpatient = rs.getBigDecimal("maxLimitOutpatient")
        val maxLimitInpatient = rs.getBigDecimal("maxLimitInpatient")

        return ExportPricePolicyResponseDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),
            siteId = rs.getObject("siteId", UUID::class.java),
            siteName = rs.getString("siteName"),

            code = rs.getString("code"),
            name = rs.getString("name"),

            effectiveDate = effectiveDate,
            expireDate = expireDate,

            effectiveDateString = DateFormatUtil.formatLocalDate(effectiveDate),
            expireDateString = DateFormatUtil.formatLocalDate(expireDate),

            documentNumber = rs.getString("documentNumber"),

            registerTypeId = rs.getObject("registerTypeId", UUID::class.java),
            registerTypeName = rs.getString("registerTypeName"),

            priceTypeId = rs.getObject("priceTypeId", UUID::class.java),
            priceTypeName = rs.getString("priceTypeName"),

            scope = getScopeDisplayName(rs.getString("scope")),

            maxLimitOutpatient = maxLimitOutpatient,
            maxLimitInpatient = maxLimitInpatient,

            maxLimitOutpatientString = NumberFormatUtil.formatNumber(maxLimitOutpatient),
            maxLimitInpatientString = NumberFormatUtil.formatNumber(maxLimitInpatient),

            description = rs.getString("description"),
            isActive = rs.getBoolean("isActive"),
            statusIsActiveString = getStatus(rs.getBoolean("isActive")),
            isDeleted = rs.getBoolean("isDeleted"),
        )
    }

    fun getScopeDisplayName(scope: String?): String? {
        return when (scope) {
            Scope.OUTPATIENT.name -> "Ngoại trú"
            Scope.INPATIENT.name -> "Nội trú"
            Scope.BOTH_IN_AND_OUT.name -> "Cả nội trú và ngoại trú"
            else -> null
        }
    }

    fun getStatus(status: Boolean?): String? {
        return when (status) {
            true -> "Hoạt động"
            false -> "Không hoạt động"
            else -> null
        }
    }
}