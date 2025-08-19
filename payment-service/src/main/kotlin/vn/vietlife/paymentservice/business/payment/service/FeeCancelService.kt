package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeCancelRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCancelResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancelDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelRepository
import java.time.LocalDateTime
import java.util.*

@Service
class FeeCancelService(
    private val feeCancelDetailRepository: FeeCancelDetailRepository,
    private val feeCancelRepository: FeeCancelRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeService: FeeService,
    private val feeDetailService: FeeDetailService,

    ) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeCancel(dto: FeeCancelRequestDTO?): HmsFeeCancel {
        try {

            val fee = feeService.cancelFee(dto?.feeNumber)
            val siteCode = "PC.AA"
            val tableName = "fee_cancel"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val feeCancel = HmsFeeCancel().apply {
                id = null
                siteId = null
                patientId = fee.pid
                registerId = fee.registerId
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
            feeDetailService.updateIsCancel(lstFeeDetail)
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
            logger.error("Error create fee_cancel: ", e)
            throw e
        }
    }

    fun getLstFeeCancelByRegisterId(registerId: UUID, pageable: Pageable): Page<FeeCancelResponse> {
        return feeCancelDetailRepository.getLstFeeCancelByRegisterId(registerId, pageable)
    }
}