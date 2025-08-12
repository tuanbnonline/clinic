package vn.vld.business.system

import org.springframework.stereotype.Service
import vn.vld.entity.system.LisServiceParameter
import java.util.*

@Service
class LisServiceParameterService(
    private val lisServiceParameterRepository: LisServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<UUID>): List<LisServiceParameter> {
        return lisServiceParameterRepository.findAllByServiceIdInAndIsDeletedFalse(serviceIds)
    }
}
