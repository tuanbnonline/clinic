package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import vn.vietlife.adminservice.business.category.repository.EmployeePartnerOrgRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class EmployeePartnerOrgService(
    repository: EmployeePartnerOrgRepository,
    objectMapper: ObjectMapper
) : ACategoryService<EmployeePartnerOrg>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE_PARTNER_ORG

}
