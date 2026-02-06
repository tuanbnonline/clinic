package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaClassDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaClass
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.PharmaClassRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import java.io.OutputStream

@Service
class PharmaClassService(
    override val repository: PharmaClassRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<PharmaClass>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_CLASS

    override fun validateCreate(entity: PharmaClass): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    override fun findAllActive(): List<PharmaClassDTO> {
        return repository.searchCommon(
            SearchModel(isActive = true), Pageable.unpaged(
                Sort.by(
                    Sort.Order(Sort.Direction.ASC, "orderNum"),
                    Sort.Order(Sort.Direction.ASC, "name"),
                )
            )
        ).content
    }

    override fun exportStreamingByPage(
        outputStream: OutputStream,
        pageFetcher: (Int, Int) -> Page<out Any>,
        pageSize: Int
    ) {
        val templateStream = FileUtils.loadExcelTemplate("/export-template/pharma-class-template.xlsx")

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
                        val realDto = dto as PharmaClassDTO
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
}