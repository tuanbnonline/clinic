package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.constant.HPDV
import vn.vietlife.paymentservice.business.payment.constant.HPMG
import vn.vietlife.paymentservice.business.payment.constant.HU
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnRequest
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeReturnResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeReturnSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeAdvance
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeReturn
import vn.vietlife.paymentservice.business.payment.repository.FeeReturnRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDateTime
import java.util.*

@Service
class FeeReturnService(
    private val feeReturnRepository: FeeReturnRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeService: FeeService,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val feeAdvanceService: FeeAdvanceService,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun saveFeeReturn(dto: FeeReturnRequest?): HmsFeeReturn {
        try {
            val siteCode = "RT." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee_return"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val employee = jpaUtils.getEmployeeByUserId(requestUtils.getUserId()!!)
            val hmsFeeReturn = HmsFeeReturn().apply {
                id = null
                siteId = requestUtils.getSiteId()
                employeeId = employee?.id
                modelMapper.map(dto, this)
                returnNo = code
                feeReturnTime = LocalDateTime.now()
            }
            feeReturnRepository.save(hmsFeeReturn)
            if (dto?.codeTypeReturn == HPDV || dto?.codeTypeReturn == HPMG) {
                feeService.updateFeeWhenReturn(hmsFeeReturn)
            }
            if (dto?.codeTypeReturn == HU) {
                feeAdvanceService.updateFeeAdvanceWhenReturn(hmsFeeReturn)
            }

            return hmsFeeReturn
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu hoàn: ", e)
            throw e
        }
    }

    fun getLstFRByRegisterIdOrServiceComboCustomerId(patientId: UUID, registerId: UUID?, serviceComboCustomerId: UUID?): List<FeeReturnResponse>? {
        return feeReturnRepository.getAllByRegisterIdOrServiceComboCustomerId(patientId, registerId, serviceComboCustomerId)
    }

    fun getFeeReturnByCombo(patientId: UUID, serviceComboCustomerId: UUID): List<FeeReturnResponse>? {
        val siteId = requestUtils.getSiteId()
        return feeReturnRepository.getFeeReturnByCombo(patientId, serviceComboCustomerId, siteId)
    }

    fun search(search: FeeReturnSearchModel, pageable: Pageable): Page<FeeReturnSearchDataModel> {
        val siteId = requestUtils.getSiteId()
        return feeReturnRepository.search(search, siteId, pageable)
    }

    fun delete(id: UUID): HmsFeeReturn? {
        return try {
            val feeReturn = feeReturnRepository.findById(id).orElse(null) ?: return null
            feeReturn.apply {
                isDeleted = true
            }.let { feeReturnRepository.save(it) }
        } catch (e: Exception) {
            logger.error("Lỗi khi xóa phiếu hoàn: ${e.message}", e)
            throw e
        }

    }
}