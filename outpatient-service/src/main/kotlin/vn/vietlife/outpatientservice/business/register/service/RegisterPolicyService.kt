package vn.vietlife.outpatientservice.business.register.service

import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.outpatientservice.business.register.constants.TypePolicy
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterPoliciesInformation
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerpolicy.RegisterPolicyModel
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPoliciesRegisterResponse
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterPolicyRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.CustomerClient
import vn.vietlife.api.internal.PaymentInternalApi
import vn.vietlife.utils.feign.dto.request.payment.DeleteByRegisterPolicy
import java.util.*

@Service
@Transactional
class RegisterPolicyService(
    private val repository: RegisterPolicyRepository,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val registerRepository: RegisterRepository,
    private val customerClient: CustomerClient,
    private val paymentClient: PaymentInternalApi, // P2: port noi bo - cung transaction
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun save(entity: RegisterPolicyEntity): RegisterPolicyEntity {
        return repository.save(entity)
    }

    fun saveAllWithRegisterId(registerId: UUID, entities: List<RegisterPolicyEntity>): List<RegisterPolicyEntity> {
        //Huy phieu mien giam
        //Lấy tất cả fee_discount có discount_ref not null
        cancelFeeDiscount(registerId, entities)

        //Xoa cac register policy cũ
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
//                    val rs = customerClient.getAndUpdateVoucherSerial(
//                        request.refValue,
//                        request.patientId,
//                        request.registerId
//                    ).data
                    val rs = customerClient.getVoucherSerialBySerial(
                        request.refValue
                    ).data?.id
                    if (rs != null) 1L to rs else 0L to null
                }

                TypePolicy.MEMBERSHIP_CARD -> {
                    val rs = customerClient.getMembershipSerial(request.refValue).data
                    if (rs != null) 1L to rs else 0L to null
                }

                else -> 1L to request.refId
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
        typePolicy: RegisterTypePolicy?,
    ): List<RegisterPolicyEntity> {
        val siteId = requestUtils.getSiteId()
        return repository.findAllByRegisterIdAndTypePolicy(patientId, registerId, typePolicy?.name, siteId)
    }

    private fun cancelFeeDiscount(registerId: UUID?, entities: List<RegisterPolicyEntity>) {
        //Xoa nhung refId ma khong duoc gui len => huy nhung mien giam co discountRef do di
        try {
            paymentClient.deleteByDiscountRefIdNotAndRegisterId(
                DeleteByRegisterPolicy(
                    registerId = registerId,
                    discountRefs = entities.mapNotNull { it.refId }
                ))
        } catch (e: Exception) {
            logger.error("Error in cancel fee discount: ${e.message}", e)
        }
        //Xoa thong tin lich su su dung

    }

    fun saveRegisterPolicy(registerPoliciesInformation: RegisterPoliciesInformation, appointmentId: UUID) {
        val combos = registerPoliciesInformation.combos.map {
            val combo =
                customerClient.searchServiceCustomerCombo(serviceCustomerComboId = it.comboId, Pageable.ofSize(1))
                    .run {
                        if (this.status == HttpStatus.OK.value()) {
                            this.data.content.first()
                        } else null
                    }
            RegisterPolicyEntity(
                refId = it.comboId,
                typePolicy = RegisterTypePolicy.SERVICE_COMBO,
                refValue = combo?.comboName,
                appointmentId = appointmentId,
            )
        }
        val voucher = registerPoliciesInformation.vouchers.map {
            val voucher = customerClient.searchVoucherSerial(voucherSerialId = it.voucherId, Pageable.ofSize(1)).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data.content.firstOrNull()
                } else null
            }
            RegisterPolicyEntity(
                refId = it.voucherId,
                typePolicy = RegisterTypePolicy.VOUCHER,
                refValue = voucher?.serial,
                appointmentId = appointmentId,
            )
        }
        val membershipCard = registerPoliciesInformation.memberCards.map {
            val card =
                customerClient.searchMembershipSerial(membershipSerialId = it.memberCardId, Pageable.ofSize(1)).run {
                    if (this.status == HttpStatus.OK.value()) {
                        this.data.content.firstOrNull()
                    } else null
                }
            RegisterPolicyEntity(
                refId = it.memberCardId,
                typePolicy = RegisterTypePolicy.MEMBERSHIP_CARD,
                refValue = card?.serial,
                appointmentId = appointmentId,
            )
        }
        val promotionProgram = registerPoliciesInformation.promotions.map {
            val program = customerClient.searchPromotionPrograms(programId = it.promotionId, Pageable.ofSize(1)).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data.content.firstOrNull()
                } else null
            }
            RegisterPolicyEntity(
                refId = it.promotionId,
                typePolicy = RegisterTypePolicy.PROMOTION_PROGRAM,
                refValue = program?.name,
                appointmentId = appointmentId,
            )
        }
        val pricePolicies = registerPoliciesInformation.pricePolicies.map {
            val pricePolicy =
                customerClient.searchPricePolicy(pricePolicyId = it.pricePolicyId, Pageable.ofSize(1)).run {
                    if (this.status == HttpStatus.OK.value()) {
                        this.data.content.firstOrNull()
                    } else null
                }
            RegisterPolicyEntity(
                refId = it.pricePolicyId,
                typePolicy = RegisterTypePolicy.PRICE_POLICY,
                refValue = pricePolicy?.name,
                appointmentId = appointmentId,
            )
        }
        if (combos.isEmpty() && voucher.isEmpty()
            && membershipCard.isEmpty() && promotionProgram.isEmpty()
            && pricePolicies.isEmpty()
        ) {
            return
        }
        saveAll(combos + voucher + membershipCard + promotionProgram + pricePolicies, appointmentId)
    }

    fun saveAll(entities: List<RegisterPolicyEntity>, appointmentId: UUID): List<RegisterPolicyEntity> {
        cancelFeeDiscount(null, entities)
        repository.deleteAllByAppointmentId(appointmentId)
        return repository.saveAll(entities)
    }

    fun getAllByAppointmentId(appointmentId: UUID): MutableList<RegisterPolicyProjection> {
        return repository.findAllByAppointmentId(appointmentId)
    }

    fun registerPromotionServices(registerId: UUID) =
        repository.registerPromotionServices(registerId, TypePolicy.PROMOTION_PROGRAM)

    fun registerPromotionTiers(registerId: UUID) =
        repository.registerPromotionTiers(registerId, TypePolicy.PROMOTION_PROGRAM)
}