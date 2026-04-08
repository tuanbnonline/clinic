package vn.vietlife.paymentservice.business.payment.service

import jakarta.servlet.http.HttpServletResponse
import jakarta.ws.rs.NotFoundException
import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceOrgSearchResponse
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
import vn.vietlife.paymentservice.business.payment.entity.InvoiceOrg
import vn.vietlife.paymentservice.business.payment.mapper.ExportInvoiceOrgMapper.mapToExportInvoiceOrgDTO
import vn.vietlife.paymentservice.business.payment.repository.InvoiceOrgRepository
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import java.util.*

@Service
class InvoiceOrgService(
    private val invoiceOrgRepository: InvoiceOrgRepository,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService
) {

    fun getAll(): List<InvoiceOrg> {
        return invoiceOrgRepository.findAll()
    }

    fun createOrUpdate(request: InvoiceOrgRequest): InvoiceOrg {
        val invoiceOrg = request.id?.let {
            invoiceOrgRepository.findByIdOrNull(it)
        } ?: InvoiceOrg()

        invoiceOrg.apply {
            code = request.code
            name = request.name
            invoiceType = request.invoiceType
            taxNumber = request.taxNumber
            administrativeUnit = request.administrativeUnit
            orgAddress = request.orgAddress
            orgFullAddress = request.orgAddress + request.administrativeUnit
            representativeName = request.representativeName
            phoneNumber = request.phoneNumber
            email = request.email
            fax = request.fax
            bankNumber = request.bankNumber
            bankId = request.bankId
        }

        return invoiceOrgRepository.save(invoiceOrg)
    }

    fun search(searchModel: InvoiceOrgSearchRequest, pageable: Pageable): Page<InvoiceOrgSearchResponse> {
        return invoiceOrgRepository.search(searchModel, pageable)
    }

    fun getById(id: UUID): InvoiceOrg =
        invoiceOrgRepository.findById(id)
            .orElseThrow { NotFoundException("InvoiceOrg not found: $id") }

    fun getDetailByInvoiceSeriesSymbol(symbol: String): InvoiceOrg =
        invoiceOrgRepository.findByInvoiceSeriesSymbol(symbol)
            ?: throw NotFoundException("Không tìm thấy invoice org với symbol: $symbol")

    fun deletedById(id: UUID): InvoiceOrg {
        val invoiceOrg = invoiceOrgRepository.findById(id)
            .orElseThrow { NotFoundException("InvoiceOrg not found: $id") }
        invoiceOrg.apply {
            isDeleted = true
        }
        invoiceOrgRepository.save(invoiceOrg)
         return invoiceOrg

    fun exportJdbcStreaming(
        searchModel: InvoiceOrgSearchRequest,
        response: HttpServletResponse
    ) {

        val (sql, params) = invoiceOrgRepository.buildExportSql(
            searchModel = searchModel,
        )

        jdbcStreamingService.checkHasData(sql, params)

        jdbcExcelExportService.export(
            response = response,
            templatePath = "/template/export/invoice-org-template.xlsx",
            sheetName = "Sheet1",
            fileName = "invoice-org-template.xlsx",
            sql = sql,
            params = params,
            mapper = ::mapToExportInvoiceOrgDTO
        )
    }

}