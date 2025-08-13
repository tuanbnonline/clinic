package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.repository.ClsServiceParameterRepository
import java.util.*

@Service
class ClsServiceParameterService(
    private val clsServiceParameterRepository: ClsServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<UUID>): List<ClsServiceParameter> {
        return clsServiceParameterRepository.findAllByServiceIdIn(serviceIds)
    }

}