package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPoliciesRegisterResponse
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterPolicyRepository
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

    fun saveAllPolicies(request: RegisterRequest, registerId: Long) {
        if (request.registerPoliciesInfo == null) {
            return
        }
        val policies = request.registerPoliciesInfo!!
        return (policies.combos + policies.vouchers + policies.memberCards + policies.promotions + policies.pricePolicies)
            .map {
                modelMapper.map(it, RegisterPolicyEntity::class.java).apply {
                    this.siteId = requestUtils.getSiteId()
                    this.registerId = registerId
                    this.registerDate = request.registerInfo?.registerDate
                }
            }.run {
                repository.deleteAllByRegisterId(registerId = registerId)
                repository.saveAll(this)
            }
    }

    fun getAllByRegisterId(id: Long): MutableList<RegisterPolicyProjection> {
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

}