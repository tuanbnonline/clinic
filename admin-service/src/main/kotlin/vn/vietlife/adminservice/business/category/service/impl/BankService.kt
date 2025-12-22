package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.Banking
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.repository.BankingRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class BankService(
    override val repository: BankingRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Banking>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.BANKING

    fun search(search: SearchModel, pageable: Pageable): Page<Banking> {
        return repository.searchCommon(search, pageable)
    }

}