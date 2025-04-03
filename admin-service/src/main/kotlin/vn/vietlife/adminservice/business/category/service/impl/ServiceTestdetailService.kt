package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceTestdetail
import vn.vietlife.adminservice.business.category.repository.ServiceTestdetailRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceTestdetailService(repository: ServiceTestdetailRepository, objectMapper: ObjectMapper) :
    ACategoryService<ServiceTestdetail>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_TESTDETAIL
}
