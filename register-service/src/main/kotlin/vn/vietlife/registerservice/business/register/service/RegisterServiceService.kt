package vn.vietlife.registerservice.business.register.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.registerservice.business.register.entity.RegisterServiceEntity

@Service
@Transactional
class RegisterServiceService {
    fun save(registerServiceEntity: RegisterServiceEntity) : RegisterServiceEntity {
        return registerServiceEntity
    }
}