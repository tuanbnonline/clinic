package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaDTO
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.entity.PharmaUnitConversion
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.PharmaValidationException
import vn.vietlife.adminservice.business.category.repository.PharmaRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.PharmaUnitConversionService
import vn.vietlife.adminservice.constant.MAX_EXPORT_ROWS
import vn.vietlife.adminservice.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.adminservice.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.string.normalizeAndRemoveDiacritics
import java.io.OutputStream
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.*

@Service
@Transactional
class PharmaService(
    override val repository: PharmaRepository,
    objectMapper: ObjectMapper,
    private val jpaUtils: JpaUtils,
    private val pharmaGroupService: PharmaGroupService,
    private val pharmaUnitConversionService: PharmaUnitConversionService,
    private val jdbcStreamingService: JdbcStreamingService
) : ACategoryService<Pharma>(repository, objectMapper) {

    @Value(value = "\${pharma.name.min-length}")
    val nameMinLength: Int? = null
    override fun validateCreate(entity: Pharma): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    @Override
    override fun create(entity: Pharma): Pharma {
        entity.apply {
            code = generateCodeThenIncrease(entity)
        }

        return super.create(entity).also {
            pharmaUnitConversionService.addPharmaUnitConversion(
                PharmaUnitConversion(
                    pharmaId = it.id,
                    level = 1,
                    sourceUnit = entity.unitStorageId
                )
            )
        }
    }

    override fun update(id: UUID, entity: Pharma): Pharma {
        return super.update(id, entity).also {
            val maxLevelUnit = pharmaUnitConversionService.getMaxLevelUnit(id)
            if (maxLevelUnit?.sourceUnit != entity.unitStorageId && maxLevelUnit != null && maxLevelUnit.level > 1) {
                throw PharmaValidationException("notValidate", "Đã khởi tạo quy đổi đơn vị lớn hơn cấp 1")
            }
            if (maxLevelUnit?.sourceUnit != entity.unitStorageId) {
                pharmaUnitConversionService.getByPharmaIdAndLevel(id, 1)?.apply {
                    sourceUnit = entity.unitStorageId
                    pharmaUnitConversionService.save(this)
                }
            }
        }
    }

    fun search(searchModel: SearchPharmaRequestDTO, pageable: Pageable): Page<PharmaDTO> {
        return repository.search(searchModel, pageable)
    }

    fun getPharmaCode(name: String): String {
        var newCode = ""
        var suffix: Int? = null
        if (name.length < nameMinLength!!) {
            throw PharmaValidationException("nameTooShort", "Name must be greater than or equal to $nameMinLength")
        }
        var nameIdx = 0
        while (newCode.length < nameMinLength!!) {
            if (name[nameIdx] != ' ') {
                newCode += name[nameIdx]
            }
            nameIdx++
        }
        newCode = newCode.normalizeAndRemoveDiacritics()

        val existsCodes = repository.getListCodeExistsByCode(newCode)
        while (existsCodes.contains((newCode + (suffix ?: "")).uppercase())) {
            suffix = (suffix ?: 0) + 1
        }
        return (newCode + (suffix ?: "")).uppercase()
    }

    fun generateCodeThenIncrease(entity: Pharma): String {
        return generateCode(entity).also {
            jpaUtils.increaseSeqByTableName("pharma")
        }
    }

    fun generateCode(entity: Pharma): String {
        val groupCode =
            pharmaGroupService.findById(entity.pharmaGroup!!).run {
                this.code
            }
        val pharmaCode = getPharmaCode(entity.name!!)

        val seq: String = "${jpaUtils.getCurrentSeqByTableName("pharma")}".padStart(4, '0')
        return "${groupCode}${pharmaCode}${seq}"
    }

    override val categoryType: CategoryType
        get() = CategoryType.PHARMA

    fun getPharmaPrice(pharmaId: UUID, priceType: UUID) = repository.getPharmaPrice(pharmaId, priceType)
    fun searchSimple(searchModel: SearchPharmaRequestDTO, pageable: Pageable): Page<PharmaDTO> {
        return repository.searchSimple(searchModel, pageable)
    }

    fun getAllPharma(): List<Pharma> {
        return repository.findByIsActiveTrueAndIsDeletedFalse()
    }

    fun getPharmaByCodes(codes: Collection<String>): List<Pharma> {
        return repository.findAllByCodeInAndIsDeletedFalseAndIsActiveTrue(codes)
    }

    fun getPharmaByIds(ids: Collection<UUID>): List<Pharma> {
        return repository.findAllByIdInAndIsDeletedFalseAndIsActiveTrue(ids)
    }

    fun getAllPharmaUnits(id: UUID): List<Category> {
        return pharmaUnitConversionService.getAllPharmaSourceUnits(id)
    }

    fun export(
        response: HttpServletResponse,
        searchModel: SearchPharmaRequestDTO
    ) {
        val firstPage = EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MAX_PAGE_SIZE_EXPORT
        ) { page, size ->
            repository.search(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "pharma-template.xlsx"
        )

        exportStreamingByPage(
            outputStream = response.outputStream,
            pageFetcher = { page, size ->
                if (page == 0) firstPage
                else repository.search(
                    searchModel,
                    PageRequest.of(page, size)
                )
            },
            pageSize = MAX_PAGE_SIZE_EXPORT
        )
    }

    override fun exportStreamingByPage(
        outputStream: OutputStream,
        pageFetcher: (Int, Int) -> Page<out Any>,
        pageSize: Int
    ) {
        val templateStream = FileUtils.loadExcelTemplate("/export-template/pharma-template.xlsx")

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
                        val realDto = dto as PharmaDTO
                        realDto.index = index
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
        searchModel: SearchPharmaRequestDTO
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            repository.search(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        normalizeSearch(searchModel)

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "pharma-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/export-template/pharma-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = buildExportSql(),
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps -> bindSearchParams(ps, searchModel) },
                    mapper = { index, rs -> mapToPharmaDTO(index, rs) }
                ) { dto ->
                    ctx.fillRows(listOf(dto))
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToPharmaDTO(index: Int, rs: ResultSet): PharmaDTO {
        return PharmaDTO(
            code = rs.getString("code"),
            name = rs.getString("name"),
            index = index,
            unitStorageName = rs.getString("unitStorageName"),
            pharmaGroupName = rs.getString("pharmaGroupName"),
            strength = rs.getString("strength"),
            codeMoh = rs.getString("codeMoh"),
            vnIndexDoc = rs.getString("vnIndexDoc"),
            registerNumber = rs.getString("registerNumber"),
            manufacturerName = rs.getString("manufacturerName"),
            countryName = rs.getString("countryName"),
        )
    }

    private fun normalizeSearch(search: SearchPharmaRequestDTO) {
        search.keyword = search.keyword?.trim()?.takeIf { it.isNotEmpty() }
        search.name = search.name?.trim()?.takeIf { it.isNotEmpty() }
        search.code = search.code?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun buildExportSql(): String {
        return """
        SELECT
            m.name,
            m.code,
            m.strength AS strength,
            m.code_moh AS codeMoh,
            m.vn_index_doc AS vnIndexDoc,
            m.register_number AS registerNumber,
            mt.name  AS pharmaTypeName,
            mg.code  AS pharmaGroupCode,
            mg.name  AS pharmaGroupName,
            c1.name  AS manufacturerName,
            c2.name  AS countryName,
            ''       AS emptyCol,
            c4.name  AS unitStorageName,
            c5.name  AS unitUseName,
            c6.name  AS dosageFormsName,
            c7.name  AS pharmaPreparationName
        FROM system.sys_pharma m
        LEFT JOIN system.sys_pharma_type mt
            ON mt.id = m.pharma_type
           AND mt.is_active = TRUE
           AND mt.is_deleted = FALSE
        LEFT JOIN system.sys_pharma_group mg
            ON mg.id = m.pharma_group
           AND mg.is_active = TRUE
           AND mg.is_deleted = FALSE
        LEFT JOIN system.sys_category c1
            ON c1.id = m.manufacturer
           AND c1.is_active = TRUE
           AND c1.is_deleted = FALSE
        LEFT JOIN system.sys_category c2
            ON c2.id = m.country
           AND c2.is_active = TRUE
           AND c2.is_deleted = FALSE
        LEFT JOIN system.sys_category c4
            ON c4.id = m.unit_storage_id
           AND c4.is_active = TRUE
           AND c4.is_deleted = FALSE
        LEFT JOIN system.sys_category c5
            ON c5.id = m.unit_use_id
           AND c5.is_active = TRUE
           AND c5.is_deleted = FALSE
        LEFT JOIN system.sys_category c6
            ON c6.id = m.dosage_forms_id
           AND c6.is_active = TRUE
           AND c6.is_deleted = FALSE
        LEFT JOIN system.sys_category c7
            ON c7.id = m.pharma_preparation
           AND c7.is_active = TRUE
           AND c7.is_deleted = FALSE
        WHERE m.is_deleted = FALSE
        AND (
              CAST(? AS TEXT) IS NULL
              OR (
                  LOWER(m.code) LIKE ?
               OR LOWER(m.name) LIKE ?
               OR LOWER(m.strength) LIKE ?
               OR LOWER(m.active_pharma_ingredient) LIKE ?
               OR LOWER(c5.name) LIKE ?
               OR LOWER(mg.name) LIKE ?
               OR LOWER(m.register_number) LIKE ?
               OR LOWER(c1.name) LIKE ?
              )
        )
        
        AND (
              CAST(? AS BOOLEAN) IS NULL
              OR m.is_active <> ?
        )
        
        AND (
              CAST(? AS UUID) IS NULL
              OR m.pharma_type = ?
        )
        
        AND (
              CAST(? AS UUID) IS NULL
              OR m.pharma_group = ?
        )
        
        AND (
              CAST(? AS TEXT) IS NULL
              OR LOWER(m.name) LIKE ?
        )
        
        AND (
              CAST(? AS TEXT) IS NULL
              OR LOWER(m.code) LIKE ?
        )
          LIMIT ?
    """.trimIndent()
    }

    private fun bindSearchParams(
        ps: PreparedStatement,
        search: SearchPharmaRequestDTO
    ) {
        var idx = 1

        fun like(value: String?): String? =
            value?.lowercase()?.let { "%$it%" }

        // keyword (1 + 8)
        ps.setString(idx++, search.keyword)
        repeat(8) {
            ps.setString(idx++, like(search.keyword))
        }

        ps.setObject(idx++, search.isInactive)
        ps.setObject(idx++, search.isInactive)

        ps.setObject(idx++, search.pharmaTypeId)
        ps.setObject(idx++, search.pharmaTypeId)

        ps.setObject(idx++, search.pharmaGroupId)
        ps.setObject(idx++, search.pharmaGroupId)

        ps.setString(idx++, search.name)
        ps.setString(idx++, like(search.name))

        ps.setString(idx++, search.code)
        ps.setString(idx++, like(search.code))

        ps.setInt(idx++, MAX_EXPORT_ROWS)
    }

}