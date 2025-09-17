package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.core.config.enum.RegisterTypePolicyEnumType
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.outpatientservice.business.register.constants.TypePolicy
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerpolicy.RegisterPolicyModel
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPoliciesRegisterResponse
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterPolicyRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.CustomerClient
import java.util.*


@Service
@Transactional
class RegisterPolicyService(
    private val repository: RegisterPolicyRepository,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val registerRepository: RegisterRepository,
    private val customerClient: CustomerClient,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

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

    @Transactional
    fun create(request: RegisterPolicyModel): Long {
        return try {
            val register = registerRepository.findById(request.registerId).get()

            val (result, refId) = when (request.typePolicy) {
                TypePolicy.VOUCHER -> {
                    val rs = customerClient.getAndUpdateVoucherSerial(
                        request.refValue,
                        request.patientId,
                        request.registerId
                    ).data
                    if (rs != null) 1L to rs else 0L to null
                }

                TypePolicy.MEMBERSHIP_CARD -> {
                    val rs = customerClient.getMembershipSerial(request.refValue).data
                    if (rs != null) 1L to rs else 0L to null
                }

                TypePolicy.SERVICE_COMBO -> {
                    1L to request.refId
                }

                else -> 1L to null
            }
            if (result == 0L) return 0L
            val registerPolicy = RegisterPolicyEntity().apply {
                modelMapper.map(request, this)
                siteId = requestUtils.getSiteId()
                this.refId = refId
                register.registerDate?.toLocalDate()?.also { registerDate = it }
            }
            repository.save(registerPolicy)
            1L
        } catch (e: Exception) {
            logger.error("Error in create register policy: ${e.message}", e)
            0L
        }
    }

    fun getLstRegisterPolicyByRegisterIdAndTypePolicy(
        patientId: UUID?,
        registerId: UUID?,
        typePolicy: RegisterTypePolicy?
    ): List<RegisterPolicyEntity> {
        val siteId = requestUtils.getSiteId()
        return repository.findAllByRegisterIdAndTypePolicy(patientId, registerId, typePolicy?.name, siteId)
    }

}