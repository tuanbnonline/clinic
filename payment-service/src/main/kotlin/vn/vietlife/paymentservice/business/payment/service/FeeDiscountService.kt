package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.paymentservice.business.payment.repository.PaymentWaitingRepository
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class FeeDiscountService(
    private val feeDiscountRepository: FeeDiscountRepository,
    private val feeDiscountDetailRepository: FeeDiscountDetailRepository,
    private val paymentWaitingRepository: PaymentWaitingRepository,
    private val modelMapper: ModelMapper
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeDiscount(dto: FeeDiscountRequestDTO?): HmsFeeDiscount {
        try {
//            val patient = paymentWaitingRepository.findInforPatientByPatientId(dto?.patientId)

            val hmsFeeDiscount = HmsFeeDiscount().apply {
                id = null
                employeeId = null // sau này lấy theo auth
                siteId = null     // sau này lấy theo auth
                discountRef = null // sau này search theo discountRefNo
                discountNo = null  // lấy random theo yêu cầu
                feeReturnTime = LocalDateTime.now()
                modelMapper.map(dto, this)
            }

            feeDiscountRepository.save(hmsFeeDiscount)

            if (hmsFeeDiscount.id != null) {
                val hmsFeeDiscountDetail = HmsFeeDiscountDetail().apply {
                    id = null
                    discountId = hmsFeeDiscount.id
                    discountNo = hmsFeeDiscount.discountNo
                    discountItem = null
                    discount = dto?.amount?.let { BigDecimal.valueOf(it) }
                    costBefore = BigDecimal.valueOf(0)
                    costAfter = BigDecimal.valueOf(0) - dto?.amount?.let { BigDecimal.valueOf(it) } as BigDecimal
                }
                feeDiscountDetailRepository.save(hmsFeeDiscountDetail)
            }

            return hmsFeeDiscount
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo HmsFeeDiscount: ", e)
            throw e
        }
    }

    fun getLstFeeDiscountByPatientId(patientId: Long): List<FeeDiscountResponseDTO> {
        return feeDiscountDetailRepository.getLstFeeDiscountByPatientId(patientId)
    }

}