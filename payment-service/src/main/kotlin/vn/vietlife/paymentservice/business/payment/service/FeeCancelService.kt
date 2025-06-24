package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeCancelRequestDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancelDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import java.time.LocalDateTime

@Service
class FeeCancelService(
    private val feeCancelDetailRepository: FeeCancelDetailRepository,
    private val feeCancelRepository: FeeCancelRepository,
    private val modelMapper: ModelMapper,
    private val feeRepository: FeeRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeDetailService: FeeDetailService,

) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeCancel(dto: FeeCancelRequestDTO?): HmsFeeCancel {
        try {
            val siteCode = "PC.AA"
            val tableName = "hms_fee_cancel"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val feeCancel = HmsFeeCancel().apply {
                id = null
                siteId = null
                cancelNo = code
                typeCancel = null // chưa biết
                feeCancel = dto?.feeCancel?.toBigDecimal()
                feeCancelReason = dto?.feeCancelReason
                feeCancelRef = dto?.feeNumber
                feeCancelNo = dto?.feeNumberNo
                employeeId = null  // đợi phân quyền
                feeCancelTime = LocalDateTime.now()
                note = dto?.note
            }

            feeCancelRepository.save(feeCancel)

            val lstFeeDetail = dto?.cancelItem
            val lstFeeCancelDetail = lstFeeDetail!!.map { it ->

                HmsFeeCancelDetail().apply {
                    id = null
                    cancelId = feeCancel.id
                    cancelNo = feeCancel.cancelNo
                    cancelItem = it
                    cancel = dto.feeCancel?.toBigDecimal()
                }
            }
            feeCancelDetailRepository.saveAll(lstFeeCancelDetail)

            return feeCancel
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu hủy thanh toán: ", e)
            throw e
        }
    }
}