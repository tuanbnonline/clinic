package vn.vld.business.system

import org.springframework.stereotype.Service
import vn.vld.business.system.entity.ClsServiceParameter

@Service
class ClsServiceParameterService(
    private val clsServiceParameterRepository: ClsServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<Long>): List<ClsServiceParameter> {
        return clsServiceParameterRepository.findAllByServiceIdIn(serviceIds)
    }
}
