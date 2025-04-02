package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceTestdetail
import vn.vietlife.adminservice.business.category.repository.ServiceTestdetailRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceTestdetailService(repository: ServiceTestdetailRepository) :
    ACategoryService<ServiceTestdetail>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_TESTDETAIL
}
