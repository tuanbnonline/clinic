package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeCancelRequestDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancel
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import java.time.LocalDateTime

@Service
class FeeCancelService(
    private val feeCancelDetailRepository: FeeCancelDetailRepository,
    private val feeCancelRepository: FeeCancelRepository,
    private val modelMapper: ModelMapper,
    private val feeRepository: FeeRepository
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeCancel(dto: FeeCancelRequestDTO?): HmsFeeCancel {
        try {
//            val fee = feeRepository.findById(dto.feeNumber)
            val feeCancel = HmsFeeCancel().apply {
                id = null
                siteId = null
//                cancelNo = generateCode()
                typeCancel = null // chưa biết
                feeCancel = dto?.amountCancel
                feeCancelReason = dto?.reasonCancel
                feeCancelRef = dto?.feeNumber
                feeCancelNo = null
                employeeId = null  // đợi phân quyền
                feeCancelTime = LocalDateTime.now()
            }

            feeCancelRepository.save(feeCancel)

            return feeCancel
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu hủy thanh toán: ", e)
            throw e
        }
    }
}