package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeAdvanceRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeAdvanceResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeAdvance
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeReturn
import vn.vietlife.paymentservice.business.payment.repository.FeeAdvanceRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Service
class FeeAdvanceService(
    private val feeAdvanceRepository: FeeAdvanceRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,

    ) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeAdvance(dto: FeeAdvanceRequestDTO?): HmsFeeAdvance {
        try {
            val siteCode = "PA." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee_advance"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val feeAdvance = HmsFeeAdvance().apply {
                id = null
                siteId = requestUtils.getSiteId()
                advanceNo = code
                feeAdvance = dto?.feeAdvance
                feeAdvanceReason = dto?.feeAdvanceReason
                feeAdvanceStatus = false
                feeAdvanceRef = null // cho TH hoàn
                feeAdvanceNo = null
                employeeId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                feeAdvanceTime = LocalDateTime.now()
                patientId = dto?.patientId
                registerId = dto?.registerId
                serviceComboCustomerId = dto?.serviceComboCustomerId
            }

            feeAdvanceRepository.save(feeAdvance)

            return feeAdvance
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu tạm ứng: ", e)
            throw e
        }
    }

    fun getLstFeeAdvance(
        patientId: UUID,
        registerId: UUID?,
        serviceComboCustomerId: UUID?,
        pageable: Pageable
    ): Page<FeeAdvanceResponse> {
        return feeAdvanceRepository.getLstFeeAdvance(patientId, registerId, serviceComboCustomerId, pageable)
    }

    fun getTotalPayment(patientId: UUID, registerId: UUID): BigDecimal? {
        return feeAdvanceRepository.getTotalPayment(patientId, registerId)
    }

    @Transactional
    fun updateFeeAdvanceWhenReturn(feeReturn: HmsFeeReturn?): HmsFeeAdvance? {
        return try {
            val feeAdvanceId = feeReturn?.feeReturnRef ?: return null
            val feeAdvance = feeAdvanceRepository.findById(feeAdvanceId).orElse(null) ?: return null
            feeAdvance.apply {
                feeAdvanceRef = feeReturn.id
                feeAdvanceNo = feeReturn.returnNo
                feeAdvanceStatus = true
            }.let { feeAdvanceRepository.save(it) }

        } catch (e: Exception) {
            logger.error("Lỗi khi cập nhật trạng thái phiếu tạm ứng khi hoàn phí: ${e.message}", e)
            throw e
        }
    }

    fun delete(id: UUID): HmsFeeAdvance? {
        return try {
            val feeAdvance = feeAdvanceRepository.findById(id).orElse(null) ?: return null
            feeAdvance.apply {
                isDeleted = true
            }.let { feeAdvanceRepository.save(it) }
        } catch (e: Exception) {
            logger.error("Lỗi khi xóa phiếu tạm ứng: ${e.message}", e)
            throw e
        }

    }
}