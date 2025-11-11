package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.paymentservice.business.payment.dto.request.FeeCancelRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.CancelReturn
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCancelResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancelDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDateTime
import java.util.*

@Service
class FeeCancelService(
    private val feeCancelDetailRepository: FeeCancelDetailRepository,
    private val feeCancelRepository: FeeCancelRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeService: FeeService,
    private val feeDetailService: FeeDetailService,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,

    ) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeCancel(dto: FeeCancelRequestDTO?): HmsFeeCancel {
        try {

            val fee = feeService.cancelFee(dto?.feeNumber)
            val siteCode = "PC." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
//            val siteCode = "PC.AA"
            val tableName = "fee_cancel"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val feeCancel = HmsFeeCancel().apply {
                id = null
                siteId = requestUtils.getSiteId()
                patientId = fee.pid
                registerId = fee.registerId
                cancelNo = code
                typeCancel = dto?.typeCancel
                feeCancel = dto?.feeCancel?.toBigDecimal()
                typeCancel = dto?.typeCancel
                feeCancelReason = dto?.feeCancelReason
                feeCancelRef = dto?.feeNumber
                feeCancelNo = dto?.feeNumberNo
                employeeId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                feeCancelTime = LocalDateTime.now()
                note = dto?.note
            }

            feeCancelRepository.save(feeCancel)

            if (fee.registerId != null) {

                val lstFeeDetail = dto?.cancelItem
                feeDetailService.updateIsCancel(lstFeeDetail)
                val lstFeeCancelDetail = lstFeeDetail!!.map { it ->

                    HmsFeeCancelDetail().apply {
                        id = null
                        cancelId = feeCancel.id
                        cancelNo = feeCancel.cancelNo
                        cancelItem = it
                        cancel = dto.feeCancel?.toBigDecimal()
                        siteId = requestUtils.getSiteId()
                    }
                }
                feeCancelDetailRepository.saveAll(lstFeeCancelDetail)
            } else {
                val feeCancelDetail = HmsFeeCancelDetail().apply {
                    id = null
                    cancelId = feeCancel.id
                    cancelNo = feeCancel.cancelNo
                    cancelItem = dto?.feeNumber
                    cancel = dto?.feeCancel?.toBigDecimal()
                    siteId = requestUtils.getSiteId()
                }
                feeCancelDetailRepository.save(feeCancelDetail)
            }

            return feeCancel
        } catch (e: Exception) {
            logger.error("Error create fee_cancel: ", e)
            throw e
        }
    }

    fun getLstFeeCancelByRegisterId(registerId: UUID, pageable: Pageable): Page<FeeCancelResponse> {
        return feeCancelDetailRepository.getLstFeeCancelByRegisterId(registerId, pageable)
    }

    fun getFeeCancelByCombo(serviceComboCustomerId: UUID, pageable: Pageable): Page<FeeCancelResponse> {
        return feeCancelDetailRepository.getFeeCancelByCombo(serviceComboCustomerId, pageable)
    }

    fun getLstFeeCancelForReturn(
        patientId: UUID?,
        registerId: UUID?,
        typeCancel: String?
    ): List<CancelReturn> {
        println(typeCancel)
        return feeCancelRepository.getLstCancelForReturn(patientId, registerId, typeCancel)
    }

    fun getFeeCancelForReturnCombo(
        patientId: UUID?,
        serviceComboCustomerId: UUID?,
        typeCancel: String?
    ): List<CancelReturn>? {
        val siteId = requestUtils.getSiteId()
        return feeCancelRepository.getLstCancelForReturnCombo(patientId, serviceComboCustomerId, typeCancel, siteId)
    }
}