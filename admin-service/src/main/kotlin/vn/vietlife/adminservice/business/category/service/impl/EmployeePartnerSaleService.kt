package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.adminservice.business.category.repository.EmployeePartnerSaleRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class EmployeePartnerSaleService(
    repository: EmployeePartnerSaleRepository,
    objectMapper: ObjectMapper
) : ACategoryService<EmployeePartnerSale>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE_PARTNER_SALE
}
