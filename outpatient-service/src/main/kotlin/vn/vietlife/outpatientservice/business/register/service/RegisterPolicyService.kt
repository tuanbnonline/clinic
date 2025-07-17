package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPoliciesRegisterResponse
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterPolicyRepository

@Service
@Transactional
class RegisterPolicyService(
    private val repository: RegisterPolicyRepository
) {

    fun save(entity: RegisterPolicyEntity): RegisterPolicyEntity {
        return repository.save(entity)
    }

    fun saveAllWithRegisterId(registerId: Long, entities: List<RegisterPolicyEntity>): List<RegisterPolicyEntity> {
        repository.deleteAllByRegisterId(registerId = registerId)
        return repository.saveAll(entities.map {
            it.registerId = registerId
            it
        })

    }

    fun getAllByRegisterId(id: Long): MutableList<RegisterPolicyProjection> {
        return repository.findAllByRegisterId(id)
    }

    fun search(searchModel: SearchRegisterPoliciesRequest): RegisterPoliciesRegisterResponse {
        return RegisterPoliciesRegisterResponse(
            registerId = searchModel.registerId,
        )
    }

}