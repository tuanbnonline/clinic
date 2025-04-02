package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.adminservice.business.category.repository.EmployeePartnerSaleRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class EmployeePartnerSaleService(repository: EmployeePartnerSaleRepository) : ACategoryService<EmployeePartnerSale>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE_PARTNER_SALE
}
