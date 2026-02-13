package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaGroupDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaGroupResponse
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaGroup
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.PharmaGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import java.io.OutputStream

@Service
class PharmaGroupService(
    override val repository: PharmaGroupRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<PharmaGroup>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_GROUP

    override fun validateCreate(entity: PharmaGroup): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun findAllDetails(): List<PharmaGroupResponse> {
        return repository.findAllDetails()
    }

    fun search(searchModel: SearchModel, pageable: Pageable): Page<PharmaGroup> {
        return repository.search(searchModel, pageable)
    }

    override fun exportStreamingByPage(
        outputStream: OutputStream,
        pageFetcher: (Int, Int) -> Page<out Any>,
        pageSize: Int
    ) {
        val templateStream = FileUtils.loadExcelTemplate("/export-template/pharma-group-template.xlsx")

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
                        val realDto = dto as PharmaGroupDTO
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