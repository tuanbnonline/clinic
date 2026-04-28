package vn.vietlife.customerservice.business.promotion.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionProgramRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.ExportPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram
import vn.vietlife.customerservice.business.promotion.exception.PromotionProgramDuplicateCodeException
import vn.vietlife.customerservice.business.promotion.exception.PromotionProgramNotFoundException
import vn.vietlife.customerservice.business.promotion.repository.PromotionProgramRepository
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.mapper.AnnotationExportMapper
import java.util.*

@Service
class PromotionProgramService(
    private val promotionProgramRepository: PromotionProgramRepository,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService
) {
    fun search(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramProjection> {
        return promotionProgramRepository.search(search, pageable)
    }

    fun searchAllDetail(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramProjection> {
        val siteIdLogin = requestUtils.getSiteId()
        return promotionProgramRepository.searchDetail(siteIdLogin, search, pageable)
    }

    fun getById(id: UUID): PromotionProgram {
        return promotionProgramRepository.findFirstByIdAndIsDeletedFalse(id)
            ?: throw PromotionProgramNotFoundException("notFound", "Không tìm thấy chương trình khuyến mãi")
    }

    fun create(request: PromotionProgramRequestDTO): PromotionProgram {
        if (promotionProgramRepository.findAllByCodeAndIsDeleted(request.code).isNotEmpty()) {
            throw PromotionProgramDuplicateCodeException("duplicateCode", "Mã chương trình khuyến mãi trùng lặp")
        }
        val entity = modelMapper.map(request, PromotionProgram::class.java)
        return promotionProgramRepository.save(entity)
    }

    fun update(id: UUID, request: PromotionProgramRequestDTO): PromotionProgram {
        getById(id)
        val sameCodeEntities = promotionProgramRepository.findAllByCodeAndIsDeleted(request.code)
        if (sameCodeEntities.find { it.id != id } != null) {
            throw PromotionProgramDuplicateCodeException("duplicateCode", "Mã chương trình khuyến mãi trùng lặp")
        }

        val entity = modelMapper.map(request, PromotionProgram::class.java).apply {
            this.id = id
        }
        return promotionProgramRepository.save(entity)
    }

    fun delete(id: UUID) {
        getById(id).apply {
            this.isDeleted = true
            promotionProgramRepository.save(this)
        }
    }

    fun exportJdbcStreaming(
        searchModel: SearchPromotionProgramDTO,
        response: HttpServletResponse
    ) {

        val siteIdLogin = requestUtils.getSiteId()

        val (sql, params) = promotionProgramRepository.buildExportSql(
            search = searchModel,
            siteIdLogin
        )

        jdbcStreamingService.checkHasData(sql, params)

        val mapper = AnnotationExportMapper(ExportPromotionProgramDTO::class.java)

        jdbcExcelExportService.export(
            response = response,
            templatePath = "/template/export/promotions-template.xlsx",
            sheetName = "Sheet1",
            fileName = "promotions-template.xlsx",
            sql = sql,
            params = params,
            mapper = mapper::map
        )
    }
}