package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.response.PharmaTypeDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.PharmaTypeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import java.io.OutputStream

@Service
class PharmaTypeService(
    override val repository: PharmaTypeRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<PharmaType>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_TYPE

    override fun validateCreate(entity: PharmaType): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    override fun exportStreamingByPage(
        outputStream: OutputStream,
        pageFetcher: (Int, Int) -> Page<out Any>,
        pageSize: Int
    ) {
        val templateStream = FileUtils.loadExcelTemplate("/export-template/pharma-type-template.xlsx")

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
                        val realDto = dto as PharmaTypeDTO
                        realDto.index = index
                        realDto.activeStatus = if (realDto.isActive == true) {
                            "Hoạt động"
                        } else {
                            "Không hoạt động"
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
}