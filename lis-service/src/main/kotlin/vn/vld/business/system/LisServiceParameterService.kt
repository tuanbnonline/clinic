package vn.vld.business.system

import org.springframework.stereotype.Service
import vn.vld.entity.system.LisServiceParameter

@Service
class LisServiceParameterService(
    private val lisServiceParameterRepository: LisServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<Long>): List<LisServiceParameter> {
        return lisServiceParameterRepository.findAllByServiceIdInAndIsDeletedFalse(serviceIds)
    }
}
