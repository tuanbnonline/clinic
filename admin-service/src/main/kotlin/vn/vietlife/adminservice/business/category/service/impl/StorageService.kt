package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.repository.StorageRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class StorageService(
    repository: StorageRepository,
    objectMapper: ObjectMapper
) : ACategoryService<Storage>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.STORAGE
}
