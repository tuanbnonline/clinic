package vn.vietlife.registerservice.business.register.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.registerservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.registerservice.business.register.repository.RegisterServiceRepository

@Service
@Transactional
class RegisterServiceService(
    private val registerServiceRepository: RegisterServiceRepository
) {
    fun search() = registerServiceRepository.search()

    fun save(registerServiceEntity: RegisterServiceEntity) : RegisterServiceEntity {
        return registerServiceRepository.save(registerServiceEntity)
    }
}