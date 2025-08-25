package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.LabMachine
import vn.vietlife.adminservice.business.category.entity.Site
import vn.vietlife.adminservice.business.category.repository.LabMachineRepository
import vn.vietlife.adminservice.business.category.repository.SiteRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class LabMachineService(override val repository: LabMachineRepository, objectMapper: ObjectMapper) :
    ACategoryService<LabMachine>(
        repository,
        objectMapper
    ) {
    override val categoryType: CategoryType
        get() = CategoryType.LAB_MACHINE

}
