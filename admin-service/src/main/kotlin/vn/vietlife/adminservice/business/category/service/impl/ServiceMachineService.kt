package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.repository.ServiceMachineRepository
import java.util.*

@Service
class ServiceMachineService(
    private val serviceMachineRepository: ServiceMachineRepository
) {

    fun getMachineGroupCodeByServiceId(serviceId: UUID): String? {
        return serviceMachineRepository.getMachineGroupCodeByServiceId(serviceId)
    }
}