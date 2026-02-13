package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.AdministrativeDivisionSearchModel
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.AdministrativeDivisionDTO
import vn.vietlife.adminservice.business.category.entity.AdministrativeDivision
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.AdministrativeDivisionNotFoundException
import vn.vietlife.adminservice.business.category.repository.AdministrativeDivisionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class AdministrativeDivisionService(
    override val repository: AdministrativeDivisionRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<AdministrativeDivision>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.ADMINISTRATIVE_DIVISION

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<AdministrativeDivisionDTO> {
        return repository.searchCommon(searchModel, pageable) as Page<AdministrativeDivisionDTO>
    }

    fun search(
        searchModel: AdministrativeDivisionSearchModel,
        pageable: Pageable,
    ): Page<AdministrativeDivision> {
        return repository.search(searchModel, pageable)
    }

    override fun findById(id: UUID): AdministrativeDivision {
        return repository.findById(id)
            .orElseThrow { AdministrativeDivisionNotFoundException("notFound", "Administrative division not found") }
    }

}