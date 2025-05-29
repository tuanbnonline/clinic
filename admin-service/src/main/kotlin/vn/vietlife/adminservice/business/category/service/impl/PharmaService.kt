package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.repository.PharmaRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class PharmaService(
    override val repository: PharmaRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Pharma>(repository, objectMapper) {
    fun search(searchModel: SearchPharmaRequestDTO, pageable: Pageable): Page<PharmaDTO> {
        return repository.search(searchModel, pageable)
    }

    override val categoryType: CategoryType
        get() = CategoryType.PHARMA

    fun getPharmaPrice(pharmaId: Long, priceType: Long): Long = repository.getPharmaPrice(pharmaId, priceType)
}