package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.paymentservice.business.payment.dto.request.DiscountSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.discount.DiscountRequest
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterPolicyResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.dto.request.payment.DeleteByRegisterPolicy
import vn.vietlife.utils.jpa.JpaUtils
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Service
class FeeDiscountService(
    private val feeDiscountRepository: FeeDiscountRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeDiscountDetailRepository: FeeDiscountDetailRepository,
    private val voucherHistoryService: VoucherHistoryService,
    private val membershipHistoryService: MembershipHistoryService,
    private val promotionUsageLogService: PromotionUsageLogService,
    private val serviceComboCustomerHistoryService: ServiceComboCustomerHistoryService,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val adminClient: AdminClient,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeDiscount(dto: FeeDiscountRequestDTO?): HmsFeeDiscount {
        try {
//            val siteCode = "PD.AA"
            val siteCode = "PD." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee_discount"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val totalAmount =
                feeDiscountRepository.getTotalAmountByRegisterIdAndPatientId(dto?.registerId, dto?.patientId)
            val hmsFeeDiscount = HmsFeeDiscount().apply {
                id = null
                modelMapper.map(dto, this)
                patientId = dto?.patientId
                registerId = dto?.registerId
                payId = null
                employeeId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                siteId = requestUtils.getSiteId()
                discountRef = dto?.discountRef
                discountRefNo = dto?.discountRefNo
                discountNo = code
                feeDiscountTime = LocalDateTime.now()
                discountReasonCode = dto?.discountReasonCode
            }

            feeDiscountRepository.save(hmsFeeDiscount)

            if (hmsFeeDiscount.id != null) {
                val discountBigDecimal = dto?.discountAmount ?: BigDecimal.ZERO
                val costAfterBigDecimal = totalAmount.subtract(discountBigDecimal)

                val hmsFeeDiscountDetail = HmsFeeDiscountDetail().apply {
                    id = null
                    discountId = hmsFeeDiscount.id
                    discountNo = hmsFeeDiscount.discountNo
                    discountItem = null
                    discount = discountBigDecimal
                    costBefore = totalAmount
                    costAfter = costAfterBigDecimal
                }

                feeDiscountDetailRepository.save(hmsFeeDiscountDetail)
            }

            return hmsFeeDiscount
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức giá trị: ", e)
            throw e
        }
    }

    fun getLstFeeDiscountByRegisterId(
        registerId: UUID,
        isPayment: Boolean,
        pageable: Pageable,
    ): Page<FeeDiscountResponseDTO> {
        return feeDiscountRepository.getLstFeeDiscountByRegisterId(registerId, isPayment, pageable)
    }

    fun getLstRegisterServiceByRegisterId(registerId: UUID, pageable: Pageable): Page<RegisterServiceDTO> {
        return feeDiscountRepository.getLstRegisterServiceByRegisterId(registerId, pageable)
    }

    @Transactional
    fun saveLstFeeDiscount(request: DiscountRequest?): Long {
        try {
            val siteCode = "PD.AA"
            val tableName = "fee_discount"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            if (request != null) {
                val feeDiscount = HmsFeeDiscount().apply {
                    id = null
                    employeeId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    siteId = requestUtils.getSiteId()
                    discountRef = request.discountDTO?.discountRef
                    discountRefNo = request.discountDTO?.discountRefNo
                    discountNo = code
                    feeDiscountTime = LocalDateTime.now()
                    discountTotal = request.discountDTO?.discountAmount
                    discountMethod = request.discountDTO?.discountMethod
                    discountReason = request.discountDTO?.discountReason
                    discountType = request.discountDTO?.discountType
                    description = request.discountDTO?.description
                    patientId = request.discountDTO?.patientId
                    registerId = request.discountDTO?.registerId
                    discountReasonCode = request.discountDTO?.discountReasonCode
                }

                feeDiscountRepository.save(feeDiscount)

                if (feeDiscount.id != null && !request.lstServiceDTO.isNullOrEmpty()) {
                    val discountDetails = request.lstServiceDTO.map { dto ->
                        HmsFeeDiscountDetail().apply {
                            id = null
                            discountId = feeDiscount.id
                            discountNo = feeDiscount.discountNo
                            discountItem = dto.registerServiceId
                            discount = dto.discountAmount
                            costBefore = dto.intoMoney
                            costAfter = dto.realRevenue
                        }
                    }
                    feeDiscountDetailRepository.saveAll(discountDetails)

                }

            }

            return 1
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức tỷ lệ: ", e)
            throw e
        }
    }

    @Transactional
    fun saveFeeDiscounts(feeDiscounts: List<DiscountRequest>) {
        feeDiscounts.forEach {
            saveLstFeeDiscount(it)
        }
    }

    fun getLstRegisterPolicyByRegisterId(registerId: UUID): List<RegisterPolicyResponse> {
        val siteId = requestUtils.getSiteId()
        return feeDiscountRepository.getLstRegisterPolicyByRegisterId(registerId, siteId)
    }

    fun search(search: DiscountSearchModel?, pageable: Pageable): Page<FeeDiscountSearchDataModel> {
        val siteId = requestUtils.getSiteId()
        return feeDiscountRepository.search(search, siteId, pageable)
    }

    fun delete(id: UUID): HmsFeeDiscount {
        val feeDiscount = feeDiscountRepository.findById(id).get()
        feeDiscount.isDeleted = true
        return feeDiscountRepository.save(feeDiscount)
    }

    fun deleteByDiscountRefIdNotAndRegisterId(request: DeleteByRegisterPolicy): List<HmsFeeDiscount> {
        if (request.registerId == null || request.discountRefs.isEmpty()) return emptyList()
        val discountReasonMap = mutableMapOf<UUID, RegisterTypePolicy?>()
        return feeDiscountRepository.findAllByDiscountRefNotInAndRegisterId(request.discountRefs, request.registerId!!)
            .map {
                it.isDeleted = true
                deleteByDiscountReasonMap(it, discountReasonMap)
                feeDiscountRepository.save(it)
            }
    }

    private fun deleteByDiscountReasonMap(
        feeDiscount: HmsFeeDiscount,
        discountReasonMap: MutableMap<UUID, RegisterTypePolicy?>,
    ): HmsFeeDiscount {
        //Neu là voucher thi xoa voucher,....
        if (feeDiscount.discountReason != null && !discountReasonMap.containsKey(feeDiscount.discountReason)) {
            val category = adminClient.getByCategoryById(feeDiscount.discountReason!!)
                .takeIf { it.status == HttpStatus.OK.value() }?.data
            discountReasonMap[feeDiscount.discountReason!!] = when (category?.code) {
                "SERVICE_COMBO" -> RegisterTypePolicy.SERVICE_COMBO
                "PRICE_POLICY" -> RegisterTypePolicy.PRICE_POLICY
                "MEMBERSHIP_CARD" -> RegisterTypePolicy.MEMBERSHIP_CARD
                "VOUCHER" -> RegisterTypePolicy.VOUCHER
                "PROMOTION_PROGRAM" -> RegisterTypePolicy.PROMOTION_PROGRAM
                else -> null
            }
        }


        when (discountReasonMap[feeDiscount.discountReason]) {
            RegisterTypePolicy.PROMOTION_PROGRAM -> promotionUsageLogService.deletePromotionUsageLogByRegisterIdAndPromotionIdId(
                feeDiscount.registerId!!,
                feeDiscount.discountRef!!,
            )

            RegisterTypePolicy.PRICE_POLICY -> null
            RegisterTypePolicy.VOUCHER -> voucherHistoryService.deleteVoucherHistoryByVoucherSerialIdAndRegisterId(
                feeDiscount.registerId!!,
                feeDiscount.discountRef!!,
            )

            RegisterTypePolicy.MEMBERSHIP_CARD -> membershipHistoryService.deleteMembershipHistoryByRegisterIdAndSerialId(
                feeDiscount.registerId!!,
                feeDiscount.discountRef!!,
            )

            RegisterTypePolicy.SERVICE_COMBO -> serviceComboCustomerHistoryService.deleteServiceComboHistoryByRegisterIdAndServiceComboCustomerId(
                feeDiscount.registerId!!,
                feeDiscount.discountRef!!,
            )

            null -> null
        }
        return feeDiscount
    }

}