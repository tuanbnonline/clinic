package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceRefRange
import vn.vietlife.adminservice.business.category.repository.ServiceRefRangeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceRefRangeService(repository: ServiceRefRangeRepository, objectMapper: ObjectMapper) :
    ACategoryService<ServiceRefRange>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_REF_RANGE
}
