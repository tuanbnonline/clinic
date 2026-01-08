package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paraclinicalservice.business.dto.response.SurgeryProcedureResultUser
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

    fun save(entity: ServiceResultProcUser): ServiceResultProcUser {
        return serviceResultProcUserRepository.save(entity)
    }

    fun deleteAllByServiceResultProcId(serviceResultProcId: UUID) {
        return serviceResultProcUserRepository.deleteAllByServiceResultProcId(serviceResultProcId)
    }

    fun deleteAllByServiceDetailId(registerServiceId: UUID): Int {
        return serviceResultProcUserRepository.deleteAllByServiceDetailId(registerServiceId)
    }

    fun findByServiceResultProcUserId(id: UUID): MutableList<SurgeryProcedureResultUser>? {
        return serviceResultProcUserRepository.findByServiceResultProcUserId(id)
    }

    fun findByRegisterServiceId(id: UUID): MutableList<SurgeryProcedureResultUser>? {
        return serviceResultProcUserRepository.findByRegisterServiceId(id)
    }
}