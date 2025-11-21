package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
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
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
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

    fun getLstRegisterServiceByRegisterId(registerId: UUID): List<RegisterServiceDTO> {
        return feeDiscountRepository.getLstRegisterServiceByRegisterId(registerId)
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
                }

                feeDiscountRepository.save(feeDiscount)

                if (feeDiscount.id != null && !request.lstServiceDTO.isNullOrEmpty()) {
                    val discountDetails = request.lstServiceDTO.map { dto ->
                        HmsFeeDiscountDetail().apply {
                            id = null
                            discountId = feeDiscount.id
                            discountNo = feeDiscount.discountNo
                            discountItem = dto.registerServiceId
                            discount = dto.discountAmount?.let { BigDecimal.valueOf(it) }
                            costBefore = dto.intoMoney?.let { BigDecimal.valueOf(it) }
                            costAfter = dto.realRevenue?.let { BigDecimal.valueOf(it) }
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
        return feeDiscountRepository.findAllByDiscountRefNotInAndRegisterId(request.discountRefs, request.registerId!!)
            .map {
                it.isDeleted = true
                when (it.discountType) {

                }

                feeDiscountRepository.save(it)
            }
    }

}