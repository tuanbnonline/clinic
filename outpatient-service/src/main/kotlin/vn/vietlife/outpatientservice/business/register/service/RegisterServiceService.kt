package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository

@Service
@Transactional
class RegisterServiceService(
    private val registerServiceRepository: RegisterServiceRepository
) {
    fun search() = registerServiceRepository.search()

    fun save(registerServiceEntity: RegisterServiceEntity): RegisterServiceEntity {
        return registerServiceRepository.save(registerServiceEntity)
    }

    fun getByCode(registerCode: String) = registerServiceRepository.getByCode(registerCode)
}