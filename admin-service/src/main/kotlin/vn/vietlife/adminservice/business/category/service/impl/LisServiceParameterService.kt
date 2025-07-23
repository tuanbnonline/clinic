package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.LisServiceParameter
import vn.vietlife.adminservice.business.category.repository.LisServiceParameterRepository

@Service
class LisServiceParameterService(
    private val lisServiceParameterRepository: LisServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<Long>): List<LisServiceParameter> {
        return lisServiceParameterRepository.findAllByServiceIdInAndIsDeletedFalse(serviceIds)
    }

}