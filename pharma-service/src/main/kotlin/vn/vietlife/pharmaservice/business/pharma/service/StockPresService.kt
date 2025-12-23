package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StorageExportStatus
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.dto.request.DispensePresRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.DispensePresRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.PayPresRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.StockDocumentRetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.StockPresDetailItemRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPresProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.ShouldCreateStockDocumentResult
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.StockPresDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.StockPresDetailResponse
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.StockPresPayResponse
import vn.vietlife.pharmaservice.business.pharma.entity.*
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresException
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.*
import vn.vietlife.saga.SagaOrchestratorBuilder
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.request.CategorySearchModel
import vn.vietlife.utils.feign.dto.request.ConclusionFeignRequest
import vn.vietlife.utils.feign.dto.request.CreatePatientDTO
import vn.vietlife.utils.feign.dto.request.ExamPrescriptionFeignRequest
import vn.vietlife.utils.feign.dto.request.payment.InvoiceHeaderFeignRequest
import vn.vietlife.utils.feign.dto.request.payment.feepharma.FeePharmaInvoicerHeaderRequest
import vn.vietlife.utils.feign.dto.request.pharma.AddNewPharmaFromPresRequest
import vn.vietlife.utils.feign.dto.request.pharma.DeletePharmaFromPresRequest
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.number.minusMC
import vn.vietlife.utils.number.mulMC
import vn.vietlife.utils.number.mulPercentMC
import vn.vietlife.utils.number.plusMC
import vn.vietlife.utils.string.generateRandomString
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class StockPresService(
    private val stockDocumentPresRepository: StockDocumentPresRepository,
    override val stockDocumentRepository: StockDocumentRepository,
    val outPatientClient: OutpatientClient,
    override val modelMapper: ModelMapper,
    private val stockDocumentService: StockDocumentService,
    stockDocumentDetailService: StockDocumentDetailService,
    private val stockDocumentPatientService: StockDocumentPatientService,
    private val storageStockBookingService: StorageStockBookingService,
    protected val bookingDetailService: StorageStockBookingDetailService,
    private val adminClient: AdminClient,
    override val i18n: I18n,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val stockDocumentPatientRepository: StockDocumentPatientRepository,
    private val feePharmaService: FeePharmaService,
    private val feePharmaStockDocService: FeePharmaStockDocService,
    private val feePharmaDetailService: FeePharmaDetailService,
    private val feePharmaDetailRepository: FeePharmaDetailRepository,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    private val feePharmaStockDocRepository: FeePharmaStockDocRepository,
    private val storageStockBookingDetailRepository: StorageStockBookingDetailRepository,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    private val invoiceHelper: InvoiceHelper,
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    stockDocumentRepository = stockDocumentRepository,
    outpatientClient = outPatientClient,
    jpaUtils = jpaUtils,
    requestUtils = requestUtils,
    stockDocumentDetailService = stockDocumentDetailService,
) {

    private final val stockDocPurposeCodeBL = StockDocPurpose.XBLNT
    private final val stockDocPurposeCodeBNNT = StockDocPurpose.XBBNNT

    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres> {
        return stockDocumentPresRepository.search(search, pageable)
    }

    fun getPresById(id: UUID): StockDocumentPresDTO {
        return StockDocumentPresDTO(
            stockDocumentPresRepository.findById(id)
                .orElseThrow { StockDocumentPresNotFoundException("notFound", "StockDocumentNotFound") })
    }

    fun create(model: StockDocumentPres): StockDocumentPresDTO {
        return StockDocumentPresDTO(stockDocumentPresRepository.save(model))
    }

    fun update(id: UUID, model: StockDocumentPres): StockDocumentPresDTO {
        getById(id)
        return StockDocumentPresDTO(
            stockDocumentPresRepository.save(model.apply { this.id = id })
        )
    }

    override fun delete(id: UUID): UUID {
        throw RuntimeException("Can not do this")
    }

    fun deleteAllAndStockDocumentPatient(presId: UUID) {
        //
    }

    fun searchPending(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresProjection> {
        return stockDocumentRepository.searchPending(search.apply {
            purposeIds = getPurposeIdsByCodes(
                listOf(
                    stockDocPurposeCodeBL,
                    stockDocPurposeCodeBNNT
                )
            )
        }, pageable = pageable)
    }


    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): Page<PresPatientSearchProjection> {
        return stockDocumentPresRepository.searchByPatient(search, pageable = pageable)

    }

    fun createTempStockDocument(model: StockDocumentRetailRequestDTO): StockDocument {
        val purpose = adminClient.search(
            CategorySearchModel(
                groupCode = CategoryGroupCode.STOCK_DOC_PURPOSE.code, code = StockDocPurpose.XBLNT.code
            ), pageable = PageRequest.of(0, 1)
        ).data.content.firstOrNull()
        if (purpose == null) {
            throw RuntimeException("purpose not found")
        }
        val patient = CreatePatientDTO(
            fullName = model.customerName,
            phoneNumber = model.customerPhone,
            gender = model.customerGender,
            dateOfBirth = model.customerDob,
            wardId = model.customerAddId,
            address = model.customerAddText,
            fullAddress = model.customerFulladd,
        )
        val patientRs = outPatientClient.createPatient(patient).data!!
        //Luu stock document
        return stockDocumentService.create(
            modelMapper.map(model, StockDocument::class.java).apply {
                this.customerId = patientRs.id
                code = "TEMP_" + generateRandomString(5)
                status = StockDocumentStatus.WAITING_EXPORT
                purposeId = purpose.id!!
                customerCode = patientRs.code
                storageOutId = model.storageOutId
                isReceived = true
            })
    }

//    fun createPresDetail(detail: StockDocumentPatientRequestDTO): MutableList<StockDocumentPatientDTO> {
//
//        //Them vao bang booking
//        if (detail.pharmaId == null || detail.storageId == null || detail.quantity == null || detail.psdId == null) {
//            throw RuntimeException("Đặt thuốc thất bại")
//        }
//        val psdDetailIds =
//            stockDocumentDetailService.deleteByPharmaIdAndPsdId(pharmaId = detail.pharmaId!!, psdId = detail.psdId!!)
//        stockDocumentPatientService.deleteByPsdDetailIds(psdDetailIds)
//
//        val createBooking = storageStockBookingService.createBooking(
//            detail.psdId!!, StorageStockBookingRequestDTO(
//                pharmaId = detail.pharmaId!!,
//                storageId = detail.storageId,
//                bookingValue = detail.quantity!!.toDouble(),
//            )
//        )
//        //Tao stockDocumentDetail,stockDocumentPatient
//        //Xoa trong detail nhung pharmaId giong thuoc dang book roi tao lai, tuong tu voi patient
//        createBooking.forEach { pharma ->
//            val documentDetail = modelMapper.map(detail, StockDocumentDetail::class.java).apply {
//                this.batchNumber = pharma.batchNumber
//                this.quantity = pharma.quantity
//                val payment = this.priceSell?.times(BigDecimal(this.quantity ?: 0.0))
//                this.vatValue = payment?.times(BigDecimal(this.vatRate ?: 0.0))?.divide(BigDecimal(100))
//                this.discountValue = payment?.times(BigDecimal(this.discountRate ?: 0.0))?.divide(BigDecimal(100))
//                this.totalPayment =
//                    payment?.plus(this.vatValue ?: BigDecimal.ZERO)?.minus(this.discountValue ?: BigDecimal.ZERO)
//            }
//            val documentPatient = modelMapper.map(detail, StockDocumentPatient::class.java)
//            stockDocumentDetailService.create(documentDetail)
//            stockDocumentPatientService.create(documentPatient.apply {
//                this.batchNumber = pharma.batchNumber
//                this.quantity = pharma.quantity
//                this.psdDetailId = documentDetail.id
//                val payment = this.priceSell?.times(BigDecimal(this.quantity ?: 0.0))
//                this.vatValue = payment?.times(BigDecimal(this.vatRate ?: 0.0))?.divide(BigDecimal(100))
//                this.discountValue = payment?.times(BigDecimal(this.discountRate ?: 0.0))?.divide(BigDecimal(100))
//                this.totalPayment =
//                    payment?.plus(this.vatValue ?: BigDecimal.ZERO)?.minus(this.discountValue ?: BigDecimal.ZERO)
//            })
//        }
//
//        return createBooking
//    }


    //Tra ve list id don thuoc
    fun searchByPatientId(patientId: UUID, type: PresType): List<UUID> {
        return when (type) {
            PresType.RETAIL -> stockDocumentService.search(
                SearchStockDocumentRequest(
                    customerId = patientId, isActive = true, stockDocPurpose = StockDocPurpose.XBLNT
                ), Pageable.unpaged()
            ).content.mapNotNull { it.getId() }

            PresType.PRESCRIPTION -> TODO()
        }
    }

    fun searchDispense(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresProjection> {
        return stockDocumentRepository.searchDispense(search.apply {
            purposeIds = getPurposeIdsByCodes(
                listOf(
                    stockDocPurposeCodeBL,
                    stockDocPurposeCodeBNNT
                )
            )
        }, pageable)
    }

    fun searchDeclined(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresProjection> {
        return stockDocumentRepository.searchDeclined(search.apply {
            purposeIds = getPurposeIdsByCodes(
                listOf(
                    stockDocPurposeCodeBL,
                    stockDocPurposeCodeBNNT
                )
            )
        }, pageable)
    }


    fun declined(body: DispensePresRequestDTO): StockDocument {
        return getById(body.psdId).run {
            isReceived = false
            getPresItemsByPsdId(body.psdId).forEach {
                storageStockBookingService.removeBooking(
                    removeValue = it.getQuantity()!!,
                    pharmaId = it.getPharmaId()!!,
                    batchNumber = it.getBatchNumber()!!,
                    storageId = this.storageOutId!!,
                )
            }
            stockDocumentRepository.save(this)
        }
    }

    fun unDeclined(body: DispensePresRequestDTO): StockDocument {
        return getById(body.psdId).run {
            isReceived = true
            getPresItemsByPsdId(body.psdId).forEach {
                storageStockBookingService.booking(
                    bookingValue = it.getQuantity()!!,
                    pharmaId = it.getPharmaId()!!,
                    batchNumber = it.getBatchNumber()!!,
                    storageId = this.storageOutId!!,
                )
            }
            stockDocumentRepository.save(this)
        }
    }


    private fun getPatientInfo(patientId: UUID): PatientFeignResponse? {
        return outpatientClient.getById(patientId).data
    }

    //Dung cho don bac si ke goi feign
    @Deprecated("Dùng kiểu mới")
    fun createStockByPres(body: ExamPrescriptionFeignRequest): String {
        return "NOT ok"
    }
//        val conclusion = modelMapper.map(body.conclusion, ConclusionFeignRequest::class.java)
//        if (conclusion?.storageId == null) {
//            throw StockDocumentPresException("storageNotFound", "Storage not found for stock document")
//        }
//        val exam = outPatientClient.getByExamId(body.examId).run {
//            if (this.status == HttpStatus.OK.value()) {
//                this.data
//            } else {
//                throw FeignException("examNotFound", "Exam not found")
//            }
//        } ?: throw StockDocumentPresException("examNotFound", "Exam not found")
//
//        val patient = outPatientClient.getById(
//            exam.patientId!!
//        ).run {
//            if (this.status == HttpStatus.OK.value()) {
//                this.data
//            } else {
//                throw FeignException("patientNotFound", "Patient not found")
//
//            }
//        } ?: throw StockDocumentPresException("patientNotFound", "Patient not found")
//
//        val stockDocument = mapToStockDocument(exam, conclusion)
//        var paymentValue = BigDecimal.ZERO
//        //Luu chung tu
//        stockDocumentRepository.save(stockDocument.apply {
//            code = generateCode()
//            customerName = patient.fullName
//            customerAddId = patient.addressId
//            customerAddText = patient.address
//            customerFulladd = patient.fullAddress
//            customerGender = patient.gender
//            customerPhone = patient.phoneNumber
//            isReceived = true
//        })
//
//        conclusion.detail?.forEach {
//            if (it.itemId == null) return@forEach
//            val distributed = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
//                storageId = conclusion.storageId!!,
//                quantity = it.totalQty?.toDouble()!!,
//                pharmaId = it.itemId!!,
//            )
//            val stockDetails = distributed.map { item -> item.toStockDocumentDetail(stockDocument.id!!) }
//
//
//            //Luu chi tiet chung tu
//            stockDocumentDetailRepository.saveAll(stockDetails)
//            //Luu chi tiet stock document patient
//            stockDetails.forEach { item ->
//                paymentValue = paymentValue.plusMC(item.totalPayment ?: BigDecimal.ZERO)
//                storageStockBookingService.bookingPharma(
//                    pharmaId = item.pharmaId!!, quantity = item.quantity!!, storageId = conclusion.storageId!!
//                )
//
//                stockDocumentPatientService.create(
//                    item.toStockDocumentPatient().apply {
//                        psdDetailId = item.id
//                        quantity = item.quantity
//                        unitId = it.unitSell
//                        unitUse = it.unitUse
//                        guideUserText = it.guideUseText
//                        note = it.note
//                        qtyPerDosage = it.qtyPerDosage?.toDouble()
//                        routeId = it.routeId
//                        dosageFrequencyId = it.dosageFrequencyId
//                        totalPayment = priceSell?.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
//                    }
////                            StockDocumentPatient (
////                            psdDetailId = item.id,
////                    pharmaId = item.pharmaId,
////                    batchNumber = item.batchNumber,
////                    requestQuantity = item.requestQuantity,
////
////                    priceSell = item.priceSell,
////                    pricePurchase = item.pricePurchase,
////                    priceBase = item.priceCost,
////                    priceTypeId = item.priceTypeId
//
//
//                )
//            }
//        }
//        stockDocumentRepository.save(stockDocument.apply {
//            this.paymentValue = paymentValue
//        })
//        //Luu stockDocumentPres
//        stockDocumentPresRepository.save(
//            StockDocumentPres(
//                psdId = stockDocument.id,
//                prescriptionId = body.prescriptionId,
//                doctorId = exam.doctorId,
//                registerId = exam.registerId,
//                patientId = exam.patientId,
//                examId = exam.id,
//            )
//        )
//        return "OK"
//    }

    private fun mapToStockDocument(request: AddNewPharmaFromPresRequest): StockDocument {
        return StockDocument(
            purposeId = getPurposeIdByCode(stockDocPurposeCodeBL),
            registerId = request.exam.registerId,
            patientId = request.exam.patientId,
            storageOutId = request.storageId,
        )
    }


    fun addMedicine(item: StockPresDetailItemRequest): List<StockDocumentDetail> {

        //Phan lo
        val batches = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
            pharmaId = item.pharmaId,
            storageId = item.storageId,
            quantity = item.quantity,
        )
        //Save vao booking
        batches.forEach { batch ->
            storageStockBookingService.booking(
                pharmaId = item.pharmaId,
                storageId = item.storageId,
                batchNumber = batch.batchNumber,
                bookingValue = batch.quantity!!
            )
        }

        //Luu vao detail
        val rs = batches.map {
            val detail = it.toStockDocumentDetail(item.psdId).apply {
                val priceSell = it.priceSell ?: BigDecimal.ZERO
                val quantity = BigDecimal.valueOf(it.quantity ?: 0.0)
                requestQuantity = item.requestQuantity ?: 0.0

                vatRate = item.vatRate
                discountRate = item.discountRate
                unitId = item.unitId
                vatValue = item.vatValue
                    ?: priceSell.mulPercentMC(item.vatRate ?: 0.0).mulMC(quantity)

                discountValue = item.discountValue
                    ?: priceSell.mulPercentMC(item.discountRate ?: 0.0).mulMC(quantity)

                totalPayment =
                    priceSell.mulMC(quantity)
                        .plusMC(vatValue ?: BigDecimal.ZERO)
                        .minusMC(discountValue ?: BigDecimal.ZERO)
                        .coerceAtLeast(BigDecimal.ZERO)
                totalPurchaseValue = priceSell.mulMC(quantity)
            }
            stockDocumentDetailRepository.save(detail)
            stockDocumentPatientRepository.save(
                detail.toStockDocumentPatient(
                    psdDetailId = detail.id,
                    reasonDiscount = item.reasonDiscount,
                    qtyPerDosage = item.qtyPerDosage,
                    dosageFrequencyId = item.dosageFrequencyId,
                    guideUserText = item.guideUserText,
                    patientId = item.patientId,
                    note = item.note,
                )
            )
            detail
        }

        updateTotalPaymentStockDocument(item.psdId)
        return rs

    }

    private fun updateTotalPaymentStockDocument(psdId: UUID): StockDocument {
        return stockDocumentService.getById(psdId).apply {
            paymentValue = stockDocumentDetailService.getAllByPsdId(psdId).fold(BigDecimal.ZERO) { acc, projection ->
                acc + (projection.getTotalPayment() ?: BigDecimal.ZERO)
            }
        }


    }

    @Transactional
    fun deleteMedicine(item: StockPresDetailItemRequest) {
        //Lay tat ca thuoc co pharmaId trong chung tu xoa di, xoa ca trong stock document patient
        val details = stockDocumentDetailService.getAllByPsdIdAndPharmaId(item.psdId, item.pharmaId)
        val detailIds = details.mapNotNull {
            it.isDeleted = true
            stockDocumentDetailRepository.save(it)
            it.id
        }
        stockDocumentPatientService.deleteByPsdDetailIds(detailIds)
        details.forEach {
            //Xoa booking
            storageStockBookingService.removeBooking(
                pharmaId = item.pharmaId, storageId = item.storageId, removeValue = it.quantity!!,
                batchNumber = it.batchNumber!!,
            )
        }
        updateTotalPaymentStockDocument(item.psdId)

//        val totalQuantity =
//            details.fold(0.0) { acc, stockDocumentDetail -> acc + (stockDocumentDetail.quantity ?: 0.0) }

    }

    fun createRetailPres(request: StockDocumentRetailRequestDTO): StockDocument? {
        val patientId = if (request.patientId == null) {
            val patient = CreatePatientDTO(
                fullName = request.customerName,
                phoneNumber = request.customerPhone,
                gender = request.customerGender,
                dateOfBirth = request.customerDob,
                wardId = request.customerAddId,
                address = request.customerAddText,
                fullAddress = request.customerFulladd,
            )
            outPatientClient.createPatient(patient).run {
                if (status == HttpStatus.OK.value() && data != null) {
                    data
                } else {
                    throw FeignException("cannotCreatePatient", "Không thể tạo mới bệnh nhân")
                }
            }!!.id
        } else {
            request.patientId
        }
        val stockDocument = modelMapper.map(request, StockDocument::class.java).apply {
            purposeId = getPurposeIdByCode(stockDocPurposeCodeBL)
            this.patientId = patientId
            code = generateCode()
            isReceived = true
            storageOutId = requestUtils.getStorageId()
        }
        //Luu stock document
        return stockDocumentService.create(stockDocument)
    }

    fun getDetailById(id: UUID): StockPresDetailResponse {
        val rs = StockPresDetailResponse()
        val stockDocument = stockDocumentRepository.findPresByDocumentId(id)
        modelMapper.map(stockDocument, rs)
        rs.items = getPresItemsByPsdId(id)

        return rs
    }

    fun getPresItemsByPsdId(id: UUID): List<StockPresDetailItemProjection> {
        return stockDocumentPatientRepository.getStockDocumentPatientsByPsdId(id)
    }

    private fun generateCode(fixCode: String = "XBL"): String {
        val now = LocalDate.now()
        val siteCode = requestUtils.getSiteCode()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("stock_pres_document")}".padStart(4, '0')
        return "${fixCode}.${siteCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_pres_document")
        }
    }

    ///Thanh toan
    @Transactional
    fun payPresById(request: PayPresRequest) {
        //Save feePharma
        val fee = FeePharma.fromPayPresRequest(request)
        feePharmaService.saveFeePharma(fee)
        val details = mutableListOf<FeePharmaDetail>()
        request.psdIds.forEach { it ->
            val stockDocument = stockDocumentService.findByIdDetail(it)
            //Search detail in psd -> map to feeDetail then save
            //Save feePharmaDetailRepository
            val detail = stockDocumentDetailService.getAllByPsdId(
                stockDocument.getId()
            )

            val feePharmaDetails = feePharmaDetailService.saveAllDetail(fee.id!!, detail.map { d ->
                FeePharmaDetail.fromStockDocumentDetailProjection(d)
            })
            details.addAll(feePharmaDetails)
            //Save feePharmaStockDoc
            feePharmaStockDocService.createPharmaStockDoc(
                feeId = fee.id!!, stockDocId = it, storageStatus = StorageExportStatus.WAITING_EXPORT,
            )
        }
        // Tạo invoice header và phát hành ở đây

        saveInvoiceHeader(fee, request, details)
    }

    private fun saveInvoiceHeader(
        fee: FeePharma,
        request: PayPresRequest,
        details: MutableList<FeePharmaDetail>,
    ) {
        val invoiceFeignRequest = invoiceHelper.createInvoiceHeaderInternalThenPublish(
            FeePharmaInvoicerHeaderRequest(
                invoiceHeader = InvoiceHeaderFeignRequest(
                    buyerTaxCode = request.buyerTaxCode,
                    buyerName = request.buyerName,
                    buyerAddress = request.buyerAddress,
                    buyerPhone = request.buyerPhone,
                    buyerBank = request.buyerBank,
                    buyerBankAccount = request.buyerBankAccount,
                    buyerEmail = request.buyerEmail,
                    buyerCitizenIdNumber = request.buyerCitizenIdNumber,
                    seriesId = request.seriesId,
                ),
                details = details.map { it.toFeePharmaDetailFeignRequest() },
                isIssueInvoice = request.isIssueInvoice,
                feeId = fee.id!!,
            )
        )
            //TODO: Chuyển trạng thái feePharma là xuất HOẶC chưa xuất hóa đơn (số hóa đơn, trạng thái,e_invoice_id)
            .run {
            }

    }

    ///Xuat ban
    fun dispensePresByIds(request: DispensePresRequest) {
        request.psdIds.forEach {
            //Ktra trang thai da xuat của chứng từ
            //Nếu đã xuất thì báo lỗi
            if (stockDocumentPresRepository.getFeePharmaByPsdId(it)?.storageStatus == StorageExportStatus.EXPORTED) {
                throw StockDocumentPresException("already dispensed", "Đơn thuốc đã xuất, không thể xuất lại")
            }
            val stockDocument = getById(it)
            //Tru booking
            val details = stockDocumentDetailService.getAllByPsdId(it)
            details.forEach { d ->
                storageStockBookingService.removeBooking(
                    pharmaId = d.getPharmaId()!!,
                    removeValue = d.getQuantity()!!,
                    storageId = request.storageId,
                    batchNumber = d.getBatchNumber()!!,
                )
                //Tru ton
                storageStockQuantityService.minusStockQuantity(
                    storageId = request.storageId,
                    pharmaId = d.getPharmaId()!!,
                    batchNumber = d.getBatchNumber()!!,
                    docRef = d.getDocRef()!!,
                    subtrahend = d.getQuantity()!!,
                )
                pharmaTransactionLogService.saveTransactionLogPresByDetail(
                    stockDocument,
                    StockDocumentDetail(d)
                )

            }
            //Chuyen trang thai
            feePharmaStockDocService.changeStorageStatusByFeeIdAndStockDocId(it, StorageExportStatus.EXPORTED)
        }

    }

    fun getPayInfo(psdIds: List<UUID>): StockPresPayResponse {
        val rs = StockPresPayResponse()

        psdIds.forEach {
            val stockDoc = getById(it)
            rs.totalPayment = rs.totalPayment.plus(stockDoc.paymentValue ?: BigDecimal.ZERO)
        }

        return rs
    }

    fun createStockDocumentForPres(request: ExamPrescriptionFeignRequest) {
        //Ktra neu co chung tu roi thi khong tao lai nua
        val pres = request.prescriptionId?.let { stockDocumentPresRepository.findFirstByPrescriptionId(it) }
            ?: throw StockDocumentPresException("prescriptionIdNull", "PrescriptionIdNull")
        //Tim chung tu theo id don thuoc, neu co roi thi thoi khong tao nua
        if (stockDocumentService.existById(pres.psdId!!)) throw StockDocumentPresException(
            "stockDocumentExist",
            "Chứng từ đã tồn tại"
        )
        //

        val conclusion = modelMapper.map(request.conclusion, ConclusionFeignRequest::class.java)
        if (conclusion?.storageId == null) {
            throw StockDocumentPresException("storageNotFound", "Storage not found for stock document")
        }
        val exam = outPatientClient.getByExamId(request.examId).run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("examNotFound", "Exam not found")
            }
        } ?: throw StockDocumentPresException("examNotFound", "Exam not found")

        val patient = outPatientClient.getById(
            exam.patientId!!
        ).run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("patientNotFound", "Patient not found")

            }
        } ?: throw StockDocumentPresException("patientNotFound", "Patient not found")

        val stockDocument = StockDocument(
            purposeId = getPurposeIdByCode(stockDocPurposeCodeBL),
            registerId = exam.registerId,
            patientId = exam.patientId,
            storageOutId = conclusion.storageId,
        )
        //Luu chung tu
        stockDocumentRepository.save(stockDocument.apply {
            code = generateCode()
            customerName = patient.fullName
            customerAddId = patient.addressId
            customerAddText = patient.address
            customerFulladd = patient.fullAddress
            customerGender = patient.gender
            customerPhone = patient.phoneNumber
            isReceived = true
        })
        //Luu stockDocumentPres
        stockDocumentPresRepository.save(
            StockDocumentPres(
                psdId = stockDocument.id,
                prescriptionId = request.prescriptionId,
                doctorId = exam.doctorId,
                registerId = exam.registerId,
                patientId = exam.patientId,
                examId = exam.id,
            )
        )
    }

    fun deleteStockDocumentForPres(presId: UUID) {
        val pres = stockDocumentPresRepository.findFirstByPrescriptionId(presId)
        val stockDocument = stockDocumentService.getById(presId)

        //Xoa booking
        stockDocumentDetailService.getAllByPsdId(pres?.psdId!!).forEach {
            storageStockBookingService.removeBooking(
                pharmaId = it.getPharmaId()!!,
                batchNumber = it.getBatchNumber()!!,
                storageId = stockDocument.storageOutId!!,
                quantity = it.getQuantity()!!
            )
        }
        //Xoa chung tu va chi tiet chung tu
        stockDocumentService.delete(pres.psdId!!)
        //Xoa trong stock pres và stock patient
        stockDocumentPresRepository.deleteByPrescriptionId(presId)
        stockDocumentPatientService.getStockDocumentPatientsByPsdId(pres.psdId!!).mapNotNull {
            it.getId()
        }.run {
            stockDocumentPatientService.deleteAllByIds(this)
        }

    }


    private fun shouldCreateStockDocument(request: AddNewPharmaFromPresRequest): ShouldCreateStockDocumentResult {
        //Ktra neu co chung tu roi thi khong tao lai nua
        //Nếu đã thanh toán hoặc đã hủy thì tạo chứng từ mới
        val existedStockDocument =
            stockDocumentPresRepository.findStockDocumentByPrescriptionIdUnPaid(request.presId)

        return if (existedStockDocument != null) {
            ShouldCreateStockDocumentResult(
                stockDocument = existedStockDocument,
                stockDocumentPres = stockDocumentPresRepository
                    .findByPsdIdAndPrescriptionId(existedStockDocument.id!!, request.presId)
            )
        } else {
            val stockDocument = stockDocumentRepository.save(
                mapToStockDocument(request).apply {
                    code = generateCode()
                    customerName = request.patient?.fullName
                    customerAddId = request.patient?.addressId
                    customerAddText = request.patient?.address
                    customerFulladd = request.patient?.fullAddress
                    customerGender = request.patient?.gender
                    customerPhone = request.patient?.phoneNumber
                    purposeId = getPurposeIdByCode(stockDocPurposeCodeBNNT)
                    isReceived = true
                }
            )

            val stockDocumentPres = stockDocumentPresRepository.save(
                StockDocumentPres(
                    psdId = stockDocument.id!!,
                    prescriptionId = request.presId,
                    doctorId = request.exam.doctorId,
                    registerId = request.exam.registerId,
                    patientId = request.exam.patientId,
                    examId = request.exam.id,
                )
            )
            ShouldCreateStockDocumentResult(
                stockDocument = stockDocument,
                stockDocumentPres = stockDocumentPres
            )
        }

    }

    fun addNewPharmaToPres(request: AddNewPharmaFromPresRequest) {

        val stockDocument = shouldCreateStockDocument(request)
        val pres = stockDocument.stockDocumentPres
        request.distributedPharma.forEach {
            if (it.quantity <= 0) return@forEach
            //Tim chung tu theo id don thuoc

//        val stockDocument = stockDocumentService.getById(pres.psdId!!)

//        //Phan lo
//        val distributedPharma = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
//            request.pharmaId,
//            request.storageId,
//            request.quantity
//        )
            //Them Booking
//            val distributed = listOf(
//                DistributedBatchPharma(
//                    pharmaId = it.pharmaId,
//                    storageId = it.storageId,
//                    quantity = it.quantity,
//                    batchNumber = it.batchNumber,
//                    priceCost = it.priceCost,
//                    priceSell = it.priceSell,
//                    expireDate = it.expireDate,
//                    pricePurchase = it.pricePurchase,
//                    docRef = it.docRef,
//                    docDate = it.docDate,
//                )
//            )
            storageStockBookingService.booking(
                pharmaId = it.pharmaId,
                storageId = it.storageId,
                batchNumber = it.batchNumber,
                bookingValue = it.quantity,
            )

            //Luu chung tu chi tiet
            val details = run {
                val quantity = it.quantity
                val priceSell = it.priceSell

                StockDocumentDetail().apply {
                    pharmaId = it.pharmaId
                    presDetailId = it.presDetailId
                    psdId = stockDocument.stockDocument.id

                    batchNumber = it.batchNumber
                    expireDate = it.expireDate

                    this.quantity = quantity
                    requestQuantity = it.requestQuantity

                    pricePurchase = it.pricePurchase
                    priceCost = it.priceCost
                    this.priceSell = priceSell

                    docRef = it.docRef
                    docReceiptId = it.docRef
                    totalPayment = priceSell?.mulMC(BigDecimal.valueOf(quantity))
                    totalPurchaseValue = priceSell?.mulMC(BigDecimal.valueOf(quantity))
                }
            }
            stockDocumentDetailRepository.save(details)


//            val details = stockDocumentDetailService.createAllByDistributed(
//                distributed, psdId = pres.psdId!!, presDetailId = it.presDetailId
//            )
            //Luu vao stock_patient
            details.let { item ->
                stockDocumentPatientService.create(
                    item.toStockDocumentPatient().apply {
                        psdDetailId = item.id
                        quantity = item.quantity
                        unitId = it.unitSell
                        unitUse = it.unitUse
                        guideUserText = it.guideUseText
                        note = it.note
                        qtyPerDosage = it.qtyPerDosage
                        routeId = it.routeId
                        dosageFrequencyId = it.dosageFrequencyId
                        totalPayment = it.priceSell?.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
                    })
            }
            updateTotalPaymentStockDocument(stockDocument.stockDocument.id!!)
        }
    }


    //Xoa tu don thuoc
    fun deletePharmaFromPres(request: DeletePharmaFromPresRequest) {
        //Nếu chưa thanh toán mới được xóa detail, thanh toán rồi thì thôi
        val existedStockDocument =
            stockDocumentPresRepository.findStockDocumentByPrescriptionIdUnPaid(request.presId) ?: return

        val pharma = request.pharma
        //Xoa booking
        storageStockBookingService.removeBooking(
            pharmaId = pharma.pharmaId,
            storageId = pharma.storageId,
            batchNumber = pharma.batchNumber,
            removeValue = pharma.quantity,
        )
        //Xoa chung tu chi tiet
        val detailIds =
            stockDocumentDetailRepository.findAllByPresDetailIdAndIsDeleted(pharma.presDetailId).mapNotNull {
                it.isDeleted = true
                stockDocumentDetailRepository.save(it)
                it.id
            }
        //Xoa trong stock_patient
        stockDocumentPatientService.deleteByPsdDetailIds(detailIds)
        updateTotalPaymentStockDocument(existedStockDocument.id!!)

    }

    fun declinedPendingPreses(): List<StockDocument>? {
        val allPendingPreses = getPurposeIdByCode(stockDocPurposeCodeBL)?.let {
            stockDocumentRepository.allPendingPreses(it)
        }?.map {
            it.isReceived = false
            try {
                bookingDetailService.restoreBookingByPatientDeclined(it.id!!)
            } catch (_: Exception) {
            }
            stockDocumentRepository.save(it)
        }

        return allPendingPreses

    }

    fun updateRetailPres(id: UUID, request: StockDocumentRetailRequestDTO): StockDocument {
        //Update benh nhan
        val patientId = if (request.patientId == null) {
            val patient = CreatePatientDTO(
                fullName = request.customerName,
                phoneNumber = request.customerPhone,
                gender = request.customerGender,
                dateOfBirth = request.customerDob,
                wardId = request.customerAddId,
                address = request.customerAddText,
                fullAddress = request.customerFulladd,
            )
            outPatientClient.createPatient(patient).run {
                if (status == HttpStatus.OK.value() && data != null) {
                    data
                } else {
                    throw FeignException("cannotCreatePatient", "Không thể tạo mới bệnh nhân")
                }
            }!!.id
        } else {
            request.patientId
        }
        val stockDocument = getById(id).apply {
            this.patientId = patientId
            customerId = patientId
            customerName = request.customerName
            customerPhone = request.customerPhone
            customerGender = request.customerGender
            customerDob = request.customerDob
            customerAddId = request.customerAddId
            customerAddText = request.customerAddText
            customerFulladd = request.customerFulladd
        }

        //Luu stock document
        return stockDocumentService.create(stockDocument)

    }

    fun payByQr(): Any {
        data class PayByQrContext(
            val context: Any? = null,
        )

        val context = PayByQrContext().apply { }
        val saga = SagaOrchestratorBuilder<PayByQrContext>()
            .step(
                name = "PayByQrStep1",
                action = { println(it.toString() + "Action") },
                compensate = { println(it.toString() + "Compensate") },
            )
            .step(
                name = "PayByQrStep2",
                action = {
                    println(it.toString() + "Action2")
                    throw Exception()
                },
                compensate = { println(it.toString() + "Compensate2") },
            )
            .build()
        saga.execute(context)

        return context
    }

}