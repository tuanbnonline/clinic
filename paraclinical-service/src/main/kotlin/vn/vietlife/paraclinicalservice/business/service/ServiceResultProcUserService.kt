package vn.vietlife.paraclinicalservice.business.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcUser
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultProcUserRepository
import java.util.*

@Service
@Transactional
class ServiceResultProcUserService(
    private val serviceResultProcUserRepository: ServiceResultProcUserRepository,

    ) {
    fun saveAll(entities: List<ServiceResultProcUser>): MutableList<ServiceResultProcUser> {
        return serviceResultProcUserRepository.saveAll(entities)
    }

    fun deleteAllByServiceResultProcId(serviceResultProcId: UUID) {
        return serviceResultProcUserRepository.deleteAllByServiceResultProcId(serviceResultProcId)
    }
}