package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.SpecsPartner
import vn.vietlife.adminservice.business.category.repository.SpecsPartnerRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class SpecsPartnerService(
    repository: SpecsPartnerRepository,
    objectMapper: ObjectMapper
) : ACategoryService<SpecsPartner>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SPECS_PARTNER
}
