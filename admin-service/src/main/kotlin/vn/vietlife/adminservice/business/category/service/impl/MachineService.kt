package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.MachineSearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Machine
import vn.vietlife.adminservice.business.category.repository.MachineRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MachineService(override val repository: MachineRepository, objectMapper: ObjectMapper) :
    ACategoryService<Machine>(
        repository,
        objectMapper
    ) {

    override val categoryType: CategoryType
        get() = CategoryType.LAB_MACHINE


    fun search(searchModel: MachineSearchModel, pageable: Pageable): Page<Machine> {
        return repository.search(searchModel, pageable)
    }

}
