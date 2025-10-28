package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceProcess
import vn.vietlife.paraclinicalservice.business.repository.ServiceProcessRepository
import java.util.*

@Service
class ServiceProcessService(
    private val serviceProcessRepository: ServiceProcessRepository
) {

    fun create(registerServiceId: UUID, registerServiceStatus: RegisterServiceStatus?): ServiceProcess {
        val serviceProcess = ServiceProcess().apply {
            this.registerServiceId = registerServiceId
            status = registerServiceStatus
        }
        return serviceProcessRepository.save(serviceProcess)
    }
}