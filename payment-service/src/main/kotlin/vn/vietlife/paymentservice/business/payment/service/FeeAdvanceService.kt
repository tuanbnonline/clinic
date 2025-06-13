package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeAdvanceRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeAdvanceResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeAdvance
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeGenerateSeq
import vn.vietlife.paymentservice.business.payment.repository.FeeAdvanceRepository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class FeeAdvanceService(
    private val feeAdvanceRepository: FeeAdvanceRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val modelMapper: ModelMapper
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeAdvance(dto: FeeAdvanceRequestDTO?): HmsFeeAdvance {
        try {

            val feeAdvance = HmsFeeAdvance().apply {
                id = null
                siteId = null
//                advanceNo = generateCode()
                feeAdvance = dto?.feeAdvance
                feeAdvanceReason = dto?.feeAdvanceType
                feeAdvanceStatus = false
                feeAdvanceRef = null // cho TH hoàn
                feeAdvanceNo = null
                employeeId = null  // đợi phân quyền
                feeAdvanceTime = LocalDateTime.now()
                patientId = dto?.patientId
                registerId = dto?.registerId
            }

            feeAdvanceRepository.save(feeAdvance)

            return feeAdvance
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu tạm ứng: ", e)
            throw e
        }
    }

    fun generateCode(): String {
        val sysDate = LocalDate.now()
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        val siteCode = "PA.AA"
        val tableName = "hms_fee_advance"
        val seq = hmsFeeGenerateSeqService.getByTableNameAndDate(tableName, sysDate)
            ?: HmsFeeGenerateSeq(tableName = tableName, currentSeq = 1, date = sysDate)

        val current = seq.currentSeq.toString().padStart(5, '0')
        hmsFeeGenerateSeqService.saveHmsFeeGenerateSeq(seq.apply { currentSeq++ })
        return "$siteCode.$date.$current";
    }

    fun getLstFeeAdvance(patientId: Long, registerId: Long): List<FeeAdvanceResponse> {
        return feeAdvanceRepository.getLstFeeAdvance(patientId, registerId)
    }
}