package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterPolicyRequest
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPoliciesRegisterResponse
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterPolicyRepository
import java.util.*
import vn.vietlife.utils.RequestUtils

@Service
@Transactional
class RegisterPolicyService(
        private val repository: RegisterPolicyRepository,
        private val modelMapper: ModelMapper,
        private val requestUtils: RequestUtils,
) {

    fun save(entity: RegisterPolicyEntity): RegisterPolicyEntity {
        return repository.save(entity)
    }

    fun saveAllWithRegisterId(registerId: UUID, entities: List<RegisterPolicyEntity>): List<RegisterPolicyEntity> {
        repository.deleteAllByRegisterId(registerId = registerId)
        return repository.saveAll(entities.map {
            it.registerId = registerId
            it
        })

    }

    fun getAllByRegisterId(id: UUID): MutableList<RegisterPolicyProjection> {
        return repository.findAllByRegisterId(id)
    }

    fun search(searchModel: SearchRegisterPoliciesRequest): RegisterPoliciesRegisterResponse {
        return RegisterPoliciesRegisterResponse(
                registerId = searchModel.registerId,
        )
    }

    fun searchDetails(searchModel: SearchRegisterPoliciesRequest): RegisterPoliciesRegisterResponse {
        return runBlocking {
            val rs = RegisterPoliciesRegisterResponse(registerId = searchModel.registerId)

            val vouchersDeferred = async { repository.searchVoucherDetail(searchModel) }
            val membershipsDeferred = async { repository.searchMembershipDetail(searchModel) }
            val promotionsDeferred = async { repository.searchPromotionDetail(searchModel) }
            val pricePoliciesDeferred = async { repository.searchPricePoliciesDetail(searchModel) }

            rs.vouchers = vouchersDeferred.await()
            rs.memberships = membershipsDeferred.await()
            rs.promotions = promotionsDeferred.await()
            rs.pricePolicies = pricePoliciesDeferred.await()

            rs
        }

    }

    fun create(request: RegisterPolicyRequest): RegisterPolicyEntity {
        val registerPolicy = RegisterPolicyEntity().apply {
            modelMapper.map(request, this)
//            this.id = id
        }
        return repository.save(registerPolicy)
    }

}