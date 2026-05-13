package vn.vietlife.paymentservice.business.payment.service

import jakarta.servlet.http.HttpServletResponse
import org.apache.commons.lang3.StringUtils
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.core.constant.payment.EInvoiceStatus
import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import vn.vietlife.paymentservice.business.payment.constant.CURRENCY_VND
import vn.vietlife.paymentservice.business.payment.constant.INVOICE_TYPE_ADD_VALUE
import vn.vietlife.paymentservice.business.payment.constant.PAYMENT_METHOD
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceDetailModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequestModel
import vn.vietlife.paymentservice.business.payment.dto.response.BuyerResponse
import vn.vietlife.paymentservice.business.payment.dto.response.ExportInvoiceHeaderDTO
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceHeaderSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import vn.vietlife.paymentservice.business.payment.repository.InvoiceHeaderRepository
import vn.vietlife.paymentservice.business.payment.repository.InvoiceOrgRepository
import vn.vietlife.paymentservice.config.FeeInvoiceClient
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.payment.*
import vn.vietlife.utils.feign.dto.request.payment.feepharma.FeePharmaInvoicerHeaderRequest
import vn.vietlife.utils.feign.dto.response.admin.InvoiceSeriesDetailFeignResponse
import vn.vietlife.utils.feign.invoice.InvoiceClient
import vn.vietlife.utils.number.NumberToVietnameseCurrency
import vn.vietlife.utils.number.addMC
import vn.vietlife.utils.number.subtractMC
import vn.vietlife.utils.payload.FeignResponse
import java.math.BigDecimal
import java.sql.ResultSet
import java.util.*

@Validated
@Service
class InvoiceHeaderService(
    private val invoiceHeaderRepository: InvoiceHeaderRepository,
    private val adminClient: AdminClient,
    private val feeRepository: FeeRepository,
    private val invoiceFeeService: InvoiceFeeService,
    private val invoiceOrgRepository: InvoiceOrgRepository,
    private val invoiceDetailService: InvoiceDetailService,
    private val feeInvoiceClient: FeeInvoiceClient,
    private val invoiceLogService: InvoiceLogService,
    private val pharmaClient: PharmaClient,
    private val invoiceClient: InvoiceClient,
    private val modelMapper: ModelMapper,
    private val jdbcStreamingService: JdbcStreamingService,

) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun createInvoiceHeaderWhenPayment(feeModel: FeeModel): InvoiceHeader? {
        var invoiceHeader: InvoiceHeader? = null
        if (feeModel.isIssueInvoice) {
            val invoiceSeries =
                adminClient.getInvoiceDetailBySymbol(feeModel.invoiceSeriesSymbol!!)
            val invoiceOrg = invoiceSeries.data?.invoiceOrgId?.let { invoiceOrgRepository.findById(it) }?.orElseThrow()
            invoiceHeader = InvoiceHeader().apply {
//            invoiceSerial = "${invoiceSeries.data?.invoiceType?.value.orEmpty()}_${invoiceSeries.data?.symbol.orEmpty()}"
                invoiceSerial = feeModel.invoiceSeriesSymbol
                invoicePattern = InvoiceType.getValue(InvoiceType.ADDED_VALUE).toString()
                seriesId = invoiceSeries.data?.seriesId
                invoiceType = INVOICE_TYPE_ADD_VALUE
                currency = CURRENCY_VND
                exchangeRate = BigDecimal(1)
                paymentMethod = PAYMENT_METHOD
                buyerTaxCode = feeModel.buyerTaxCode
                buyerName = feeModel.buyerName
                buyerEmail = feeModel.buyerEmail
                buyerPhone = feeModel.buyerPhone
                buyerAddress = feeModel.buyerAddress
                buyerBank = feeModel.buyerBank
                buyerBankAccount = feeModel.buyerBankAccount
                buyerCitizenIdNumber = feeModel.buyerCitizenIdNumber
                subTotalAmount = feeModel.totalPayment
                totalVatAmount = BigDecimal(0)
                discountAmount = feeModel.discount ?: BigDecimal.ZERO
                grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
                    .add(totalVatAmount ?: BigDecimal.ZERO)
                    .subtract(discountAmount ?: BigDecimal.ZERO)
                amountInWords = NumberToVietnameseCurrency.read(grandTotal)
                status = InvoiceHeaderStatus.DRAFT

                //seller được lấy theo thông tin từ org_id từ quyển biên lai
                sellerTaxCode = invoiceOrg?.code
                sellerName = invoiceOrg?.name
                sellerAddress = invoiceOrg?.orgAddress
                sellerPhone = invoiceOrg?.phoneNumber
                sellerBankAccount = invoiceOrg?.bankNumber
                sellerEmail = invoiceOrg?.email
            }
            invoiceHeaderRepository.save(invoiceHeader)
        }

        return invoiceHeader
    }

    fun search(search: InvoiceHeaderSearchModel, pageable: Pageable): Page<InvoiceHeaderSearchDataModel> {
        if (StringUtils.isBlank(search.invoiceNumber)) {
            search.invoiceNumber = null
        }
        if (StringUtils.isBlank(search.symbol)) {
            search.symbol = null
        }
        if (StringUtils.isBlank(search.createdBy)) {
            search.createdBy = null
        }
        val (fromDate, toDate) =
            DateRangeUtils.toDateTimeRange(
                search.fromDate,
                search.toDate
            )
        return invoiceHeaderRepository.search(fromDate, toDate, search, pageable)
    }

    fun createOrUpdate(model: InvoiceRequestModel): InvoiceHeader {
        val invoiceHeaderRequest = model.invoiceHeader
        val feeIds: MutableCollection<UUID> =
            model.invoiceHeader.lstFeeIds.filterNotNull().toMutableList()
        val invoiceHeader: InvoiceHeader
        if (invoiceHeaderRequest.invoiceTypeCode == "XDV") {
            invoiceHeader = createByFee(model, feeIds)
        } else {
            invoiceHeader = createByFeePharma(model, feeIds)
        }

//        val lstFee = feeIds.let { feeRepository.findAllByIdIn(it) }
//        val invoiceHeader = InvoiceHeader().apply {
//            invoiceSerial = invoiceHeaderRequest.invoiceSeriesSymbol
//            invoicePattern = 1.toString()
//
//            invoiceType = INVOICE_TYPE_ADD_VALUE
//            currency = CURRENCY_VND
//            exchangeRate = BigDecimal(1)
//            paymentMethod = PAYMENT_METHOD
//            buyerTaxCode = invoiceHeaderRequest.buyerTaxCode
//            buyerName = invoiceHeaderRequest.buyerName
//            buyerEmail = invoiceHeaderRequest.buyerEmail
//            buyerPhone = invoiceHeaderRequest.buyerPhone
//            buyerAddress = invoiceHeaderRequest.buyerAddress
//            buyerBank = invoiceHeaderRequest.buyerBank
//            buyerBankAccount = invoiceHeaderRequest.buyerBankAccount
//            buyerCitizenIdNumber = invoiceHeaderRequest.buyerCitizenIdNumber
//            subTotalAmount = lstFee.sumOf { it.feePaymentTotal ?: BigDecimal.ZERO }
//            subTotalAmount = model.lstInvoiceDetailModel
//                .sumOf { it.intoMoney ?: BigDecimal.ZERO }
//            totalVatAmount = BigDecimal(0)
//            discountAmount = lstFee.sumOf { it.feeDiscount ?: BigDecimal.ZERO }
//            grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
//                .add(totalVatAmount ?: BigDecimal.ZERO)
//                .subtract(discountAmount ?: BigDecimal.ZERO)
//            amountInWords = NumberToVietnameseCurrency.read(grandTotal)
//            status = InvoiceHeaderStatus.DRAFT
//        }
//        invoiceHeaderRepository.save(invoiceHeader)
//        val invoiceFees = invoiceFeeService.createMultipleInvoiceFee(model.invoiceHeader.lstFeeIds, invoiceHeader.id)
//        model.lstInvoiceDetailModel
//            .takeIf { it.isNotEmpty() }
//            ?.let { services ->
//                val lstInvoiceDetail =
//                    invoiceDetailService.createAll(services, invoiceHeader.id)
//
//                val invoiceRequest = InvoiceRequest(invoiceHeader, invoiceFees, lstInvoiceDetail)
//                println(invoiceRequest)
//                invoiceClient.createInvoice(invoiceRequest)
//            }
//
//        //phát hành hóa đơn
//        try {
//            val invoiceLogPublish = invoiceClient.publishInvoice(invoiceHeader.id!!)
//            invoiceLogService.create(invoiceHeader.id!!, invoiceLogPublish)
//            model.invoiceHeader.lstFeeIds
//                .takeIf { it.isNotEmpty() }
//                ?.let { ids ->
//                    val fees = feeRepository.findAllById(ids)
//                    fees.forEach { it.feeStatus = 1 }
//                    feeRepository.saveAll(fees)
//                }
//
//        } catch (e: Exception) {
//            logger.error("Lỗi phát hành hóa đơn khi cấp hóa đơn: ${e.message}", e)
//            throw e
//        }

        return invoiceHeader
    }

    fun createByFee(model: InvoiceRequestModel, feeIds: MutableCollection<UUID>): InvoiceHeader {
        val invoiceHeaderRequest = model.invoiceHeader
        val lstFee = feeIds.let { feeRepository.findAllByIdIn(it) }
        val invoiceHeader = InvoiceHeader().apply {
            invoiceSerial = invoiceHeaderRequest.invoiceSeriesSymbol
            invoicePattern = 1.toString()
            invoiceType = INVOICE_TYPE_ADD_VALUE
            currency = CURRENCY_VND
            exchangeRate = BigDecimal(1)
            paymentMethod = PAYMENT_METHOD
            buyerTaxCode = invoiceHeaderRequest.buyerTaxCode
            buyerName = invoiceHeaderRequest.buyerName
            buyerEmail = invoiceHeaderRequest.buyerEmail
            buyerPhone = invoiceHeaderRequest.buyerPhone
            buyerAddress = invoiceHeaderRequest.buyerAddress
            buyerBank = invoiceHeaderRequest.buyerBank
            buyerBankAccount = invoiceHeaderRequest.buyerBankAccount
            buyerCitizenIdNumber = invoiceHeaderRequest.buyerCitizenIdNumber
            subTotalAmount = lstFee.sumOf { it.feePaymentTotal ?: BigDecimal.ZERO }
            subTotalAmount = model.lstInvoiceDetailModel
                .sumOf { it.intoMoney ?: BigDecimal.ZERO }
            totalVatAmount = BigDecimal(0)
            discountAmount = lstFee.sumOf { it.feeDiscount ?: BigDecimal.ZERO }
            grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
                .add(totalVatAmount ?: BigDecimal.ZERO)
                .subtract(discountAmount ?: BigDecimal.ZERO)
            amountInWords = NumberToVietnameseCurrency.read(grandTotal)
            status = InvoiceHeaderStatus.DRAFT
        }
        invoiceHeaderRepository.save(invoiceHeader)
        val invoiceFees = invoiceFeeService.createMultipleInvoiceFee(model.invoiceHeader.lstFeeIds, invoiceHeader.id)
        model.lstInvoiceDetailModel
            .takeIf { it.isNotEmpty() }
            ?.let { services ->
                val lstInvoiceDetail =
                    invoiceDetailService.createAllByFee(services, invoiceHeader.id)

                val invoiceRequest = InvoiceRequest(invoiceHeader, invoiceFees, lstInvoiceDetail)
                println(invoiceRequest)
                feeInvoiceClient.createInvoice(invoiceRequest)
            }

        //phát hành hóa đơn
        try {
            val invoiceLogPublish = feeInvoiceClient.publishInvoice(invoiceHeader.id!!)
            if (invoiceLogPublish.status == 200 && invoiceLogPublish.data != null && (invoiceLogPublish.data as List).isNotEmpty()) {

                val response = invoiceLogPublish.data as List<InvoiceLogPublishResponse>
                invoiceLogService.create(invoiceHeader.id!!, response)

                val issuedItem = response.find { it.eInvoiceStatus == EInvoiceStatus.ISSUED }
                if (issuedItem != null) {
                    val invoiceCode = issuedItem.eInvoiceCode

                    val invoiceNumber = invoiceCode
                        ?.substringAfter("-")
                        ?.trim()

                    // set invoice number
                    invoiceHeader.invoiceNumber = invoiceNumber

                    // update lại trạng thái invoice header
                    invoiceHeader.status = InvoiceHeaderStatus.ISSUED
                    invoiceHeaderRepository.save(invoiceHeader)

                    model.invoiceHeader.lstFeeIds
                        .takeIf { it.isNotEmpty() }
                        ?.let { ids ->
                            val fees = feeRepository.findAllById(ids)
                            fees.forEach { it.feeStatus = 1 }
                            feeRepository.saveAll(fees)
                        }
                }
            }


        } catch (e: Exception) {
            logger.error("Lỗi phát hành hóa đơn thu phí dịch vụ khi cấp hóa đơn: ${e.message}", e)
            throw e
        }
        return invoiceHeader
    }

    fun createByFeePharma(model: InvoiceRequestModel, feeIds: MutableCollection<UUID>): InvoiceHeader {
        val invoiceHeaderRequest = model.invoiceHeader
        val lstFeePharma = feeIds.let { pharmaClient.getAllFeePharmaByIds(it).data } ?: emptyList()
        val invoiceHeader = InvoiceHeader().apply {
            invoiceSerial = invoiceHeaderRequest.invoiceSeriesSymbol
            invoicePattern = 1.toString()
            invoiceType = INVOICE_TYPE_ADD_VALUE
            currency = CURRENCY_VND
            exchangeRate = BigDecimal(1)
            paymentMethod = PAYMENT_METHOD
            buyerTaxCode = invoiceHeaderRequest.buyerTaxCode
            buyerName = invoiceHeaderRequest.buyerName
            buyerEmail = invoiceHeaderRequest.buyerEmail
            buyerPhone = invoiceHeaderRequest.buyerPhone
            buyerAddress = invoiceHeaderRequest.buyerAddress
            buyerBank = invoiceHeaderRequest.buyerBank
            buyerBankAccount = invoiceHeaderRequest.buyerBankAccount
            buyerCitizenIdNumber = invoiceHeaderRequest.buyerCitizenIdNumber
            subTotalAmount = lstFeePharma.sumOf { it.feePaymentTotal ?: BigDecimal.ZERO }
            subTotalAmount = model.lstInvoiceDetailModel
                .sumOf { it.intoMoney ?: BigDecimal.ZERO }
            totalVatAmount = BigDecimal(0)
            discountAmount = lstFeePharma.sumOf { it.feeDiscount ?: BigDecimal.ZERO }
            grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
                .add(totalVatAmount ?: BigDecimal.ZERO)
                .subtract(discountAmount ?: BigDecimal.ZERO)
            amountInWords = NumberToVietnameseCurrency.read(grandTotal)
            status = InvoiceHeaderStatus.DRAFT
        }
        invoiceHeaderRepository.save(invoiceHeader)
        val invoiceFees = invoiceFeeService.createMultipleInvoiceFee(model.invoiceHeader.lstFeeIds, invoiceHeader.id)
        model.lstInvoiceDetailModel
            .takeIf { it.isNotEmpty() }
            ?.let { services ->
                val lstInvoiceDetail =
                    invoiceDetailService.createAllByFeePharma(services, invoiceHeader.id)

                val invoiceRequest = InvoiceRequest(invoiceHeader, invoiceFees, lstInvoiceDetail)
                println(invoiceRequest)
                feeInvoiceClient.createInvoice(invoiceRequest)
            }

        //phát hành hóa đơn
//        try {
//            val invoiceLogPublish = feeInvoiceClient.publishInvoice(invoiceHeader.id!!)
//            if (invoiceLogPublish.status == 200 && invoiceLogPublish.data != null && (invoiceLogPublish.data as List).isNotEmpty()) {
//                invoiceLogService.create(invoiceHeader.id!!, invoiceLogPublish.data as List)
//            }
//
//            model.invoiceHeader.lstFeeIds
//                .takeIf { it.isNotEmpty() }
//                ?.let { ids ->
//                    val fees = feeRepository.findAllById(ids)
//                    fees.forEach { it.feeStatus = 1 }
//                    feeRepository.saveAll(fees)
//                }
//
//        } catch (e: Exception) {
//            logger.error("Lỗi phát hành hóa đơn thu thuốc khi cấp hóa đơn: ${e.message}", e)
//            throw e
//        }
        try {
            val invoiceLogPublish = feeInvoiceClient.publishInvoice(invoiceHeader.id!!)
            if (invoiceLogPublish.status == 200 && invoiceLogPublish.data != null && (invoiceLogPublish.data as List).isNotEmpty()) {

                val response = invoiceLogPublish.data as List<InvoiceLogPublishResponse>
                invoiceLogService.create(invoiceHeader.id!!, response)

                val issuedItem = response.find { it.eInvoiceStatus == EInvoiceStatus.ISSUED }
                if (issuedItem != null) {
                    val invoiceCode = issuedItem.eInvoiceCode

                    val invoiceNumber = invoiceCode
                        ?.substringAfter("-")
                        ?.trim()

                    // set invoice number
                    invoiceHeader.invoiceNumber = invoiceNumber

                    // update lại trạng thái invoice header
                    invoiceHeader.status = InvoiceHeaderStatus.ISSUED
                    invoiceHeaderRepository.save(invoiceHeader)

                    model.invoiceHeader.lstFeeIds
                        .takeIf { it.isNotEmpty() }
                        ?.let { ids ->
                            val fees = feeRepository.findAllById(ids)
                            fees.forEach { it.feeStatus = 1 }
                            feeRepository.saveAll(fees)
                        }
                }
            }

        } catch (e: Exception) {
            logger.error("Lỗi phát hành hóa đơn thu thuốc khi cấp hóa đơn: ${e.message}", e)
            throw e
        }
        return invoiceHeader
    }

    @Transactional
    fun saveFromFeePharma(@Validated request: FeePharmaInvoicerHeaderRequest): List<InvoiceLogPublishResponse> {
        val invoiceSeries = getInvoiceSeries(request.invoiceHeader.seriesId!!)
            .takeIf { it.status == HttpStatus.OK.value() }
            ?.data ?: throw Exception("Không tìm thấy ký hiệu hóa đơn")
        //Lưu header
        val header = InvoiceHeader(request.invoiceHeader).apply {
            val total = (subTotalAmount ?: BigDecimal.ZERO)
                .addMC(totalVatAmount ?: BigDecimal.ZERO)
                .subtractMC(discountAmount ?: BigDecimal.ZERO)
//            subTotalAmount = lstFeePharma.sumOf { it.feePaymentTotal ?: BigDecimal.ZERO }
//            subTotalAmount = model.lstInvoiceDetailModel
//                .sumOf { it.intoMoney ?: BigDecimal.ZERO }
//            totalVatAmount = request.invoiceHeader.totalVatAmount
//            discountAmount = request.invoiceHeader.discountAmount
            invoiceSerial = invoiceSeries.symbol
            sellerTaxCode = invoiceSeries.orgTaxNumber
            sellerName = invoiceSeries.orgName
            sellerAddress = invoiceSeries.orgOrgAddress
            sellerPhone = invoiceSeries.orgPhoneNumber
            sellerBankAccount = invoiceSeries.orgBankNumber
            sellerEmail = invoiceSeries.orgEmail

            seriesId = request.invoiceHeader.seriesId
            grandTotal = total
            amountInWords = NumberToVietnameseCurrency.read(total)

        }
        invoiceHeaderRepository.save(header)
        //Lưu detail
        val invoiceItemModels = request.details.map {
            InvoiceDetailModel(
                itemName = it.pharmaName,
                itemCode = it.pharmaCode,
                itemId = it.pharmaId,
                unit = it.unit,
                quantity = it.quantity.toLong(),
                price = it.feePriceCash,

                )
        }
        adminClient.updateInvoiceSeries(invoiceSeries.symbol!!)

        val invoiceItems = invoiceDetailService.createAllByFeePharma(invoiceItemModels, header.id)
        //Lưu invoiceFee
        val invoiceFees = invoiceFeeService.createMultipleInvoiceFee(listOf(request.feeId), header.id)

        return InvoiceFeignRequest(
            modelMapper.map(header, InvoiceHeaderFeignRequest::class.java),
            invoiceFees.map {
                modelMapper.map(it, InvoiceFeeFeignRequest::class.java)
            },
            invoiceItems.map {
                modelMapper.map(it, InvoiceDetailFeignRequest::class.java)
            }
        ).let {
            if (request.isIssueInvoice) {
                try {
                    //Phát hành và lưu log
                    val invoice = invoiceClient.createInvoice(it)
                    val invoiceLogPublish = invoiceClient.publishInvoice(header.id!!)
                    if (invoiceLogPublish.status == 200 && invoiceLogPublish.data != null && (invoiceLogPublish.data as List).isNotEmpty()) {
                        invoiceLogService.create(header.id!!, invoiceLogPublish.data as List)
                    }
                    //Lưu log
                    invoiceLogPublish.data ?: emptyList<InvoiceLogPublishResponse>()
                } catch (e: Exception) {
                    logger.error("Lỗi phát hành hóa đơn thu thuốc khi cấp hóa đơn: ${e.message}", e)
                    throw e
                }
            } else emptyList()
        }

    }


    fun getInvoiceSeries(invoiceSeriesId: UUID): FeignResponse<InvoiceSeriesDetailFeignResponse> {
        return adminClient.getInvoiceDetailById(invoiceSeriesId)
    }

    fun getInfoBuyerByPatientId(patientId: UUID): BuyerResponse? {
        return invoiceHeaderRepository.getInfoBuyerByPatientId(patientId)
    }

    fun printInvoice(invoiceHeaderId: UUID): ByteArray? {
        val result = feeInvoiceClient.viewInvoiceHeader(invoiceHeaderId)
        return result
    }

    fun exportJdbcStreaming(
        searchModel: InvoiceHeaderSearchModel,
        response: HttpServletResponse,
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            search(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/invoice-header-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "invoice-header-template.xlsx"
        )

        val (fromDate, toDate) =
            DateRangeUtils.toDateTimeRange(
                searchModel.fromDate,
                searchModel.toDate
            )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportInvoiceHeaderDTO>()

            val sql = invoiceHeaderRepository.buildExportSql(
                fromDate,
                toDate,
                searchModel,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportInvoiceHeaderDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportInvoiceHeaderDTO(
        index: Int,
        rs: ResultSet,
    ): ExportInvoiceHeaderDTO {

        val createdAt = rs.getTimestamp("createdAt")
        val status = rs.getString("status")

        return ExportInvoiceHeaderDTO(

            index = index,

            invoiceHeaderId = rs.getObject("invoiceHeaderId", UUID::class.java),
            invoiceNumber = rs.getString("invoiceNumber"),

            buyerName = rs.getString("buyerName"),
            buyerCompany = rs.getString("buyerCompany"),
            buyerAddress = rs.getString("buyerAddress"),
            buyerTaxCode = rs.getString("buyerTaxCode"),
            buyerBank = rs.getString("buyerBank"),

            createdBy = rs.getString("createdBy"),
            statusString = StatusLabelUtils.getInvoiceStatusLabel(status),
            symbol = rs.getString("symbol"),
            createdAtString = DateFormatUtil.formatDateTimeString(createdAt, "dd/MM/yyyy HH:mm"),
        )
    }

    fun getDetail(invoiceHeaderId: UUID): InvoiceHeader? {
        return invoiceHeaderRepository.findById(invoiceHeaderId).orElse(null)
    }
}