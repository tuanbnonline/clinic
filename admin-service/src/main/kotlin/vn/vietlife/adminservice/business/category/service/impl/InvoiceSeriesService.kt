package vn.vietlife.adminservice.business.category.service.impl

import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesRequest
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesSearchModel
import vn.vietlife.adminservice.business.category.dto.response.InvoiceSeriesSearchDataModel
import vn.vietlife.adminservice.business.category.entity.InvoiceSeries
import vn.vietlife.adminservice.business.category.repository.InvoiceSeriesRepository
import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.utils.RequestUtils

@Service
class InvoiceSeriesService(
    private val invoiceSeriesRepository: InvoiceSeriesRepository,
    private val requestUtils: RequestUtils
) {

    fun createOrUpdate(request: InvoiceSeriesRequest) {
        val entity = request.seriesId?.let { id ->
            invoiceSeriesRepository.findById(id).orElse(InvoiceSeries())
        } ?: InvoiceSeries()

        entity.invoiceType = request.invoiceType
        entity.symbol = request.symbol
        entity.startNo = request.startNo
        entity.endNo = request.endNo
        entity.siteId = request.siteId
        entity.status = request.status
        entity.invoiceOrgId = request.invoiceOrgId

        invoiceSeriesRepository.save(entity)
    }

    fun search(searchModel: InvoiceSeriesSearchModel, pageable: Pageable): Page<InvoiceSeriesSearchDataModel> {
        val siteId = requestUtils.getSiteId()
        if (StringUtils.isBlank(searchModel.invoiceType)) {
            searchModel.invoiceType = null
        }
        if (StringUtils.isBlank(searchModel.status)) {
            searchModel.status = null
        }
        return invoiceSeriesRepository.search(searchModel, siteId, pageable)
    }

    fun getByTypeAndCode(
        invoiceType: InvoiceType,
        categoryCode: String,
        groupCategoryCode: String,
    ): InvoiceSeries? {
        val status = InvoiceSeriesStatus.ACTIVE

        return invoiceSeriesRepository.findByInvoiceTypeAndCategoryCodeAndGroupCategoryCodeAndStatusIsActive(
            invoiceType,
            categoryCode,
            groupCategoryCode,
            status
        )
    }

}