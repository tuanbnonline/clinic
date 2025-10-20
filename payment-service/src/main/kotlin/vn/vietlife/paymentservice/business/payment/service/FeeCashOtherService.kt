package vn.vietlife.paymentservice.business.payment.service

import FeeCashOtherRequest
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.cashother.FeeCashOtherSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCashOtherSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCashOther
import vn.vietlife.paymentservice.business.payment.repository.FeeCashOtherRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils

@Service
class FeeCashOtherService(
    private val feeCashOtherRepository: FeeCashOtherRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,

    ) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun saveFeeCashOther(dto: FeeCashOtherRequest?): HmsFeeCashOther {
        try {
//            val siteCode = "PO.AA"
            val siteCode = "PO." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee_cash_other"
            val codeRender = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val feeCashOther = HmsFeeCashOther().apply {
                id = null
                code = codeRender
                siteId = requestUtils.getSiteId()
                modelMapper.map(dto, this)
            }
            feeCashOtherRepository.save(feeCashOther)

            return feeCashOther
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu chi khác: ", e)
            throw e
        }
    }

    fun search(search: FeeCashOtherSearchModel, pageable: Pageable): Page<FeeCashOtherSearchDataModel> {
        return feeCashOtherRepository.search(search, pageable)
    }
}