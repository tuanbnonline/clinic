package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServicePriceDetailService(repository: ServicePriceDetailRepository) : ACategoryService<ServicePriceDetail>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_PRICE_DETAIL
}
