package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseRequest
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeExpenseSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeExpense
import vn.vietlife.paymentservice.business.payment.repository.FeeExpenseRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils

@Service
class FeeExpenseService(
    private val feeExpenseRepository: FeeExpenseRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,

    ) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun saveFeeExpense(dto: FeeExpenseRequest?): HmsFeeExpense {
        try {
//            val siteCode = "PE.AA"
            val siteCode = "PE." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee_expense"
            val codeRender = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val hmsFeeExpense = HmsFeeExpense().apply {
                id = null
                siteId = requestUtils.getSiteId()
                code = codeRender
                modelMapper.map(dto, this)
            }
            feeExpenseRepository.save(hmsFeeExpense)

            return hmsFeeExpense
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu chi khác: ", e)
            throw e
        }
    }

    fun search(search: FeeExpenseSearchModel, pageable: Pageable): Page<FeeExpenseSearchDataModel> {
        return feeExpenseRepository.search(search, pageable)
    }
}