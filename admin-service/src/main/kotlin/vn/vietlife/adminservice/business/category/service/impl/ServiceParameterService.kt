package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.ServiceParameter
import vn.vietlife.adminservice.business.category.repository.ServiceParameterRepository

@Service
class ServiceParameterService(
    private val serviceParameterRepository: ServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<Long>): List<ServiceParameter> {
        return serviceParameterRepository.findAllByServiceIdInAndIsDeletedFalse(serviceIds)
    }

}