package vn.vietlife.adminservice.business.category.service.impl

import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.ReceiptBookRequest
import vn.vietlife.adminservice.business.category.dto.request.ReceiptBookSearchModel
import vn.vietlife.adminservice.business.category.dto.response.ReceiptBookSearchDataModel
import vn.vietlife.adminservice.business.category.entity.ReceiptBook
import vn.vietlife.adminservice.business.category.repository.ReceiptBookRepository
import vn.vietlife.utils.RequestUtils

@Service
class ReceiptBookService(
    private val receiptBookRepository: ReceiptBookRepository,
    private val requestUtils: RequestUtils
) {

    fun createOrUpdate(request: ReceiptBookRequest) {
        val entity = request.seriesId?.let { id ->
            receiptBookRepository.findById(id).orElse(ReceiptBook())
        } ?: ReceiptBook()

        entity.invoiceType = request.invoiceType
        entity.symbol = request.symbol
        entity.startNo = request.startNo
        entity.endNo = request.endNo
        entity.siteId = request.siteId
        entity.status = request.status

        receiptBookRepository.save(entity)
    }

    fun search(searchModel: ReceiptBookSearchModel, pageable: Pageable): Page<ReceiptBookSearchDataModel> {
        val siteId = requestUtils.getSiteId()
        if (StringUtils.isBlank(searchModel.invoiceType)) {
            searchModel.invoiceType = null
        }
        if (StringUtils.isBlank(searchModel.status)) {
            searchModel.status = null
        }
        return receiptBookRepository.search(searchModel, siteId, pageable)
    }

}