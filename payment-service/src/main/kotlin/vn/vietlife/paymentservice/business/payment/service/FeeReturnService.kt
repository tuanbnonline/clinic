package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnRequest
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeReturnResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeReturnSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeReturn
import vn.vietlife.paymentservice.business.payment.repository.FeeReturnRepository
import java.time.LocalDateTime
import java.util.*

@Service
class FeeReturnService(
    private val feeReturnRepository: FeeReturnRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeService: FeeService,
    private val modelMapper: ModelMapper
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun saveFeeReturn(dto: FeeReturnRequest?): HmsFeeReturn {
        try {
            val siteCode = "RT.AA"
            val tableName = "hms_fee_return"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val hmsFeeReturn = HmsFeeReturn().apply {
                id = null
                modelMapper.map(dto, this)
                returnNo = code
                feeReturnTime = LocalDateTime.now()
            }

            feeService.updateFeeWhenReturn(hmsFeeReturn)
            feeReturnRepository.save(hmsFeeReturn)

            return hmsFeeReturn
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu hoàn: ", e)
            throw e
        }
    }

    fun getLstFeeReturnByPatientIdAndRegisterId(patientId: UUID, registerId: UUID): List<FeeReturnResponse> {
        return feeReturnRepository.getLstFRByPatientIdAndRegisterId(patientId, registerId)
    }

    fun search(search: FeeReturnSearchModel, pageable: Pageable): Page<FeeReturnSearchDataModel> {
        return feeReturnRepository.search(search, pageable)
    }
}