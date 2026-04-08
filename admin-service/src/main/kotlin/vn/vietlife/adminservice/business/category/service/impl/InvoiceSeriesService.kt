package vn.vietlife.adminservice.business.category.service.impl

import jakarta.persistence.EntityNotFoundException
import jakarta.servlet.http.HttpServletResponse
import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesRequest
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesSearchModel
import vn.vietlife.adminservice.business.category.dto.response.InvoiceSeriesProjection
import vn.vietlife.adminservice.business.category.dto.response.InvoiceSeriesSearchDataModel
import vn.vietlife.adminservice.business.category.entity.InvoiceSeries
import vn.vietlife.adminservice.business.category.mapper.ExportInvoiceSeriesMapper.mapToExportInvoiceSeriesDTO
import vn.vietlife.adminservice.business.category.repository.InvoiceSeriesRepository
import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class InvoiceSeriesService(
    private val invoiceSeriesRepository: InvoiceSeriesRepository,
    private val requestUtils: RequestUtils,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService
) {

    fun createOrUpdate(request: InvoiceSeriesRequest) {
        val lstEntityNotPriority = request.invoiceType?.let { invoiceSeriesRepository.findAllByInvoiceType(it) }
        if (lstEntityNotPriority != null && request.priority == true) {
            lstEntityNotPriority.forEach { item ->
                item.priority = false
            }
            invoiceSeriesRepository.saveAll(lstEntityNotPriority)
        }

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
        entity.priority = request.priority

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

    fun updateCurrentNo(symbol: String): InvoiceSeries {
        val invoiceSeries = invoiceSeriesRepository.findBySymbol(symbol)
            ?: throw IllegalArgumentException("Không tìm thấy series với symbol: $symbol")

        val current: Int? = invoiceSeries.currentNo ?: invoiceSeries.startNo
        val next = current?.plus(1)

        if (next != null) {
            if (invoiceSeries.endNo != null && next > invoiceSeries.endNo!!) {
                throw IllegalStateException("Số hóa đơn đã vượt quá giới hạn endNo")
            }
        }

        invoiceSeries.currentNo = next

        return invoiceSeriesRepository.save(invoiceSeries)
    }

    fun delete(seriesId: UUID): InvoiceSeries {

        val invoiceSeries = invoiceSeriesRepository.findById(seriesId)
            .orElseThrow { EntityNotFoundException("Không tìm thấy series với id: $seriesId") }

        invoiceSeries.isDeleted = true
        return invoiceSeriesRepository.save(invoiceSeries)
    }

    fun getDetailById(seriesId: UUID): InvoiceSeriesProjection {
        return invoiceSeriesRepository.getDetailById(seriesId)
    }

    fun getDetailBySymbol(symbol: String): InvoiceSeriesProjection {
        return invoiceSeriesRepository.getDetailBySymbol(symbol)
    }

    fun exportJdbcStreaming(
        searchModel: InvoiceSeriesSearchModel,
        response: HttpServletResponse
    ) {

        val (sql, params) = invoiceSeriesRepository.buildExportSql(
            siteId = requestUtils.getSiteId(),
            searchModel = searchModel,
        )

        jdbcStreamingService.checkHasData(sql, params)

        jdbcExcelExportService.export(
            response = response,
            templatePath = "/export-template/invoice-series-template.xlsx",
            sheetName = "Sheet1",
            fileName = "invoice-series-template.xlsx",
            sql = sql,
            params = params,
            mapper = ::mapToExportInvoiceSeriesDTO
        )
    }

}