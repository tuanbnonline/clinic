package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterServiceRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceDTO
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceFeignDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.paymentservice.business.payment.repository.PaymentWaitingRepository
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Service
class FeeDiscountService(
    private val feeDiscountRepository: FeeDiscountRepository,
    private val paymentWaitingRepository: PaymentWaitingRepository,
    private val feeDiscountDetailRepository: FeeDiscountDetailRepository,
    private val modelMapper: ModelMapper
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeDiscount(dto: FeeDiscountRequestDTO?): HmsFeeDiscount {
        try {
//            val patient = paymentWaitingRepository.findInforPatientByRegisterId(dto?.registerId)

            val hmsFeeDiscount = HmsFeeDiscount().apply {
                id = null
                modelMapper.map(dto, this)
                registerId = dto?.registerId
                employeeId = null // sau này lấy theo auth
                siteId = null     // sau này lấy theo auth
                discountRef = null // sau này search theo discountRefNo
                discountNo = null  // lấy random theo yêu cầu
                feeReturnTime = LocalDateTime.now()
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
            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức giá trị: ", e)
            throw e
        }
    }

    fun getLstFeeDiscountByPatientId(patientId: Long): List<FeeDiscountResponseDTO> {
        return feeDiscountDetailRepository.getLstFeeDiscountByPatientId(patientId)
    }

    fun getLstRegisterServiceByPatientId(patientId: Long): List<RegisterServiceDTO> {
        return feeDiscountRepository.getLstRegisterServiceByPatientId(patientId)
    }

    @Transactional
    fun saveLstFeeDiscount(lstDTO: List<RegisterServiceRequestDTO>?): Long {
        try {

            if (!lstDTO.isNullOrEmpty()) {
                val feeDiscountList = lstDTO.map { dto ->
                    val entity = HmsFeeDiscount().apply {
                        id = null
                        employeeId = null // TODO
                        siteId = null     // TODO
                        discountRef = null
                        discountNo = UUID.randomUUID().toString()
                        feeReturnTime = LocalDateTime.now()
                        discountTotal = dto.discountAmount?.let { BigDecimal.valueOf(it) }
                    }
                    modelMapper.map(dto, entity)
                    entity
                }

                val savedFeeDiscounts = feeDiscountRepository.saveAll(feeDiscountList)

                val feeDiscountDetailList =
                    savedFeeDiscounts.mapIndexed<HmsFeeDiscount, HmsFeeDiscountDetail> { index, saved ->
                        val dto = lstDTO[index]
                        val discountAmount = dto.discountAmount?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO

                        HmsFeeDiscountDetail().apply {
                            id = null
                            discountId = saved.id
                            discountNo = saved.discountNo
                            discountItem = dto.registerServiceId
                            discount = discountAmount
                            costBefore = dto.intoMoney?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO
                            costAfter = dto.realRevenue?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO
                        }
                    }

                feeDiscountDetailRepository.saveAll(feeDiscountDetailList)
            }

            return 1;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức tỷ lệ: ", e)
            throw e
        }
    }

}