package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaPrice
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.exception.PharmaPriceInvalidException
import vn.vietlife.adminservice.business.category.exception.PharmaPriceNotFoundException
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.constant.MAX_EXPORT_ROWS
import vn.vietlife.adminservice.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.adminservice.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import vn.vietlife.utils.feign.common.FileClient
import java.io.OutputStream
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.LocalDate
import java.util.*

@Service
class PharmaPriceService(
    override val repository: PharmaPriceRepository,
    private val pharmaPriceDetailTempService: PharmaPriceDetailTempService,
    private val categoryRepository: CategoryRepository,
    objectMapper: ObjectMapper,
    private val modelMapper: ModelMapper,
    private val fileClient: FileClient,
    private val jdbcStreamingService: JdbcStreamingService
) : ACategoryService<PharmaPrice>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_PRICE

    fun create(dto: PharmaPriceRequestDTO): PharmaPrice {
        val pharmaPrice = PharmaPrice().apply {
            modelMapper.map(dto, this)
            id = null
        }
        repository.save(pharmaPrice)
        //Upload file
        dto.attachment?.let {
            fileClient.uploadLocalSingleFile(
                it,
                objectId = pharmaPrice.id!!,
                ObjectType.SERVICE_PRICE
            )
        }

        return pharmaPrice
    }

    fun searchPharmaPrice(dto: SearchModel, pageable: Pageable): Page<out Any>? {
        return searchCommon(dto.apply {
            if (dto.keyword?.isBlank() == true) {
                dto.keyword = null
            }
        }, pageable)
    }

    fun update(id: UUID, dto: PharmaPriceRequestDTO): PharmaPrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "PharmaPriceNotFound") }
            .apply {
                modelMapper.map(dto, this)
                this.id = id
                repository.save(this)
                pharmaPriceDetailTempService.updateTempByPharmaPrice(this)
            }
    }

    fun delete(id: UUID): PharmaPrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                isDeleted = true
                repository.save(this)
            }
    }

    fun apply(id: UUID): Boolean {
        //Tim trang thai chua duyet
        val approveStateId =
            categoryRepository.findApproveId(groupCode = "PHARMA_PRICE_STATE") ?: throw CategoryNotFoundException(
                "notFound",
                "Can not find approve state id"
            )
        //Kiem tra trang thai duyet neu chua thi bao loi
        findById(id).run {
            if (this.state != approveStateId) {
                throw PharmaPriceInvalidException("cannotApply", "Chưa phê duyệt, không thể áp dụng")
            }
            if (this.isActive) {
                throw PharmaPriceInvalidException("cannotApply", "Không thể áp dụng lại bảng giá đang áp dụng")
            }
        }
        //TH1: chua den ngay hieu luc thi không có gì xảy ra
        //TH2: đến ngày hiệu lực thì cập nhật vào bảng detail và history
        val csp = findById(id)
        //TH chua den ngay hieu luc
        if (csp.date!!.isAfter(LocalDate.now())) {
            throw PharmaPriceInvalidException("chuaDenNgayHieuLuc", "Chưa đến ngày hiệu lực")
        }
        //TH đã đến ngày hiệu lực
        else {
            val currentVersion = repository.findCurrentVersionBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
                csp.siteId!!, csp.priceType!!
            )
            //Bỏ bảng giá cũ với siteId,priceTypeId, gán bảng giá cũ trong service_price isActive = false
            repository.findBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(csp.siteId!!, csp.priceType!!).forEach {
                it.isActive = false
                repository.save(it)
            }
            csp.isActive = true
            csp.version = currentVersion + 1
            repository.save(csp)

            //Copy bang temp -> detail voi co csp = id
            //Luu xong vao detail luu tiep vao bang history
            pharmaPriceDetailTempService.transferToDetailAndHistory(csp)
        }

        return true

    }

    fun approve(id: UUID): Boolean {
        val approveStateId =
            categoryRepository.findApproveId(groupCode = CategoryGroupCode.PHARMA_PRICE_STATE.code)
                ?: throw CategoryNotFoundException(
                    "notFound",
                    "Can not find approve state id"
                )
        //Chuyen trang thai hien tai
        findById(id).run {
            if (this.state == approveStateId) {
                throw PharmaPriceInvalidException("approved", "Can not approved again")
            }
            this.state = approveStateId
            repository.save(this)
        }
        return true

    }

    fun findByIdDetail(id: UUID): PharmaPriceDTO {
        return repository.findByIdDetail(id) ?: throw PharmaPriceNotFoundException(
            "notFound",
            "PharmaPriceNotFound"
        )
    }

    fun export(
        response: HttpServletResponse,
        searchModel: SearchModel
    ) {
        val normalizedSearchModel = searchModel.copy().apply {
            if (keyword?.isBlank() == true) keyword = null
        }

        val firstPage = EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MAX_PAGE_SIZE_EXPORT
        ) { page, size ->
            searchCommon(
                normalizedSearchModel,
                PageRequest.of(page, size)
            ) ?: Page.empty()
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "pharma-price-template.xlsx"
        )

        exportStreamingByPage(
            outputStream = response.outputStream,
            pageFetcher = { page, size ->
                if (page == 0) firstPage
                else searchCommon(
                    normalizedSearchModel,
                    PageRequest.of(page, size)
                ) ?: Page.empty()
            },
            pageSize = MAX_PAGE_SIZE_EXPORT
        )

    }

    override fun exportStreamingByPage(
        outputStream: OutputStream,
        pageFetcher: (Int, Int) -> Page<out Any>,
        pageSize: Int
    ) {
        val templateStream = FileUtils.loadExcelTemplate("/export-template/pharma-price-template.xlsx")

        templateStream.use { template ->
            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                outputStream,
                template,
                "Sheet1"
            )

            try {
                EasyExcelUtil.streamByPage(
                    pageSize = pageSize,
                    fetcher = { page, size ->
                        pageFetcher(page, size)
                    },
                    mapper = { index, dto ->
                        val realDto = dto as PharmaPriceDTO
                        realDto.index = index
                        realDto.effectiveDateString = DateFormatUtil.format(realDto.date)
                        realDto.activeStatus = if (realDto.isActive == true) {
                            "Có hiệu lực"
                        } else {
                            "Không hiệu lực"
                        }
                        realDto
                    }
                ) { rows ->
                    ctx.fillRows(rows)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    fun exportJdbcStreaming(
        response: HttpServletResponse,
        searchModel: SearchModel
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            searchCommon(
                searchModel,
                PageRequest.of(page, size)
            ) ?: Page.empty()
        }

        normalizeSearch(searchModel)

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "pharma-price-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/export-template/pharma-price-template.xlsx")

        templateStream.use { template ->
            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = buildExportPriceSql(),
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps -> bindExportPriceParams(ps, searchModel) },
                    mapper = { index, rs -> mapToPharmaPriceDTO(index, rs) }
                ) { dto ->
                    ctx.fillRows(listOf(dto))
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToPharmaPriceDTO(
        index: Int,
        rs: ResultSet
    ): PharmaPriceDTO {
        return PharmaPriceDTO(
            index = index,
            docNum = rs.getString("docNum"),
            siteName = rs.getString("siteName"),
            effectiveDateString = DateFormatUtil.format(
                rs.getDate("effectiveDate")?.toLocalDate()
            ),
            priceTypeName = rs.getString("priceTypeName"),
            description = rs.getString("description"),
            stateName = rs.getString("stateName"),
            activeStatus = if (rs.getBoolean("isActive")) {
                "Có hiệu lực"
            } else {
                "Không hiệu lực"
            }
        )
    }

    private fun buildExportPriceSql(): String {
        return """
            SELECT
                sp.doc_num as docNum,
                sp.date as effectiveDate,
                sp.description as description,
                sp.is_active as isActive,
                s.name   AS siteName,
                c1.name  AS stateName,
                c2.name  AS priceTypeName
            FROM system.sys_pharma_price sp
            LEFT JOIN system.sys_site s
                ON sp.site_id = s.id
               AND s.is_active = TRUE
               AND s.is_deleted = FALSE
            LEFT JOIN system.sys_category c1
                ON sp.state = c1.id
               AND c1.is_active = TRUE
               AND c1.is_deleted = FALSE
            LEFT JOIN system.sys_category c2
                ON sp.price_type = c2.id
               AND c2.is_active = TRUE
               AND c2.is_deleted = FALSE
            WHERE sp.is_deleted = FALSE
          AND (
                CAST(? AS TEXT) IS NULL
                OR LOWER(sp.name) LIKE ?
              )
          AND (
                CAST(? AS TEXT) IS NULL
                OR LOWER(sp.code) LIKE ?
              )
          AND (
                CAST(? AS TEXT) IS NULL
                OR LOWER(sp.doc_num) LIKE ?
                OR LOWER(sp.description) LIKE ?
              )
          AND (
                CAST(? AS BOOLEAN) IS NULL
                OR sp.is_active = ?
              )
        LIMIT ?
    """.trimIndent()
    }

    private fun bindExportPriceParams(
        ps: PreparedStatement,
        search: SearchModel
    ) {
        var idx = 1

        fun like(value: String?): String? =
            value?.lowercase()?.let { "%$it%" }

        ps.setString(idx++, search.name)
        ps.setString(idx++, like(search.name))

        ps.setString(idx++, search.code)
        ps.setString(idx++, like(search.code))

        ps.setString(idx++, search.keyword)
        ps.setString(idx++, like(search.keyword))
        ps.setString(idx++, like(search.keyword))

        ps.setObject(idx++, search.isActive)
        ps.setObject(idx++, search.isActive)

        ps.setInt(idx++, MAX_EXPORT_ROWS)
    }

    private fun normalizeSearch(search: SearchModel) {
        search.keyword = search.keyword?.trim()?.takeIf { it.isNotEmpty() }
    }

}