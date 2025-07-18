package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.adminservice.business.category.entity.ServiceParameter
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.ServiceGroupRepository
import vn.vietlife.adminservice.business.category.repository.ServiceParameterRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceParameterService(
    private val serviceParameterRepository: ServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<Long>): List<ServiceParameter> {
        return serviceParameterRepository.findAllByServiceIdIn(serviceIds)
    }

}