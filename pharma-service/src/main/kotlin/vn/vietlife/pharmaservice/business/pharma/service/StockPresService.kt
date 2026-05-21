package vn.vietlife.pharmaservice.business.pharma.service

//import vn.vietlife.pharmaservice.business.nationalprescription.service.NationalPrescriptionService
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.payment.DiscountReasonCode
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.pharma.StorageExportStatus
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.nationalprescription.service.NationalPrescriptionService
import vn.vietlife.pharmaservice.business.pharma.dto.request.DispensePresRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.*
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPresProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.*
import vn.vietlife.pharmaservice.business.pharma.entity.*
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresException
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresNotFoundException
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockBookingDetailNotEnoughException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPatientRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPresRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.CustomerClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.common.PaymentClient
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
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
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
    override val i18n: I18n,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val stockDocumentPatientRepository: StockDocumentPatientRepository,
    private val feePharmaService: FeePharmaService,
    private val feePharmaStockDocService: FeePharmaStockDocService,
    private val feePharmaDetailService: FeePharmaDetailService,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    private val invoiceHelper: InvoiceHelper,
    private val nationalPrescriptionService: NationalPrescriptionService,
    private val paymentClient: PaymentClient,
    private val customerClient: CustomerClient,
) : StockDocumentService(
    stockDocumentRepository = stockDocumentRepository,
    modelMapper = modelMapper,
    outpatientClient = outPatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,
    i18n = i18n

) {
    private final val logger = LoggerFactory.getLogger(this::class.java)

    //Bán lẻ
    private final val stockDocPurposeCodeBL = StockDocPurpose.XBLNT

    //Ngoại trú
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
        throw RuntimeException("Không thể thực hiện")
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
            siteId = requestUtils.getSiteId()
            storageId = requestUtils.getStorageId()

        }, pageable = pageable)
    }

    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): Page<PresPatientSearchProjection> {
        return stockDocumentPresRepository.searchByPatient(search, pageable = pageable)

    }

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
            siteId = requestUtils.getSiteId()
            storageId = requestUtils.getStorageId()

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
            siteId = requestUtils.getSiteId()
            storageId = requestUtils.getStorageId()
        }, pageable)
    }

    fun declined(body: DispensePresRequestDTO): StockDocument {
        return getById(body.psdId).run {
            isReceived = false
            val details = stockDocumentDetailService.getAllDetailByPsdId(body.psdId)
            val pharmaQuantityMap = details.groupingBy { it.pharmaId }
                .fold(0.0) { acc, item ->
                    acc + (item.quantity ?: 0.0)
                }

            details.forEach {
                it.preQuantity = pharmaQuantityMap.getOrDefault(it.pharmaId, 0.0)

                storageStockBookingService.removeBooking(
                    removeValue = it.quantity!!,
                    pharmaId = it.pharmaId!!,
                    batchNumber = it.batchNumber!!,
                    storageId = this.storageOutId!!,
                )
                stockDocumentDetailRepository.save(it)
            }

            stockDocumentRepository.save(this)
        }
    }

    fun unDeclined(body: DispensePresRequestDTO): StockDocument {
        val olds = stockDocumentDetailService.getAllDetailByPsdId(body.psdId)
        return getById(body.psdId).run {
            val days = 5
            if (this.purposeId == getPurposeIdByCode(stockDocPurposeCodeBNNT) &&
                this.date!!.plusDays(days.toLong())
                    .isBefore(LocalDate.now())
            ) {
                throw StockDocumentPresException("over5Day", "Đơn thuốc bác sỹ kê đã quá $days ngày")
            }

            isReceived = true
            //Lấy summary detail ra phân lô lại rồi lưu vào detail
            val details = getSummaryDetailByPsdId(body.psdId)
            details.forEach {
                try {
                    val request = StockPresDetailItemRequest(
                        pharmaId = it.getPharmaId()!!,
                        requestQuantity = it.getRequestQuantity(),
                        unitId = it.getUnitId(),
                        quantity = it.getQuantity()!!,
                        note = it.getNote(),
                        guideUserText = it.getGuideUserText(),
                        storageId = this.storageOutId!!,
                        psdId = this.id!!,
                        patientId = this.patientId,
                    )
                    addMedicine(
                        item = request
                    )
                } catch (e: StorageStockBookingDetailNotEnoughException) {
                    logger.info("Không đủ số lượng cho dược: ${it.getPharmaId()!!} với số lượng ${it.getQuantity()}")
                    return@forEach
                }
            }
            olds.forEach {
                it.isDeleted = true
                stockDocumentDetailRepository.save(it)
            }
            stockDocumentRepository.save(this)
        }
    }

    private fun getPatientInfo(patientId: UUID): PatientFeignResponse? {
        return outpatientClient.getById(patientId).data
    }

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

            val receiptDetail = stockDocumentDetailService.findDetailByPharmaIdDocReceiptIdAndBatchNumber(
                pharmaId = it.pharmaId,
                docReceiptId = it.docRef!!,
                batchNumber = it.batchNumber,
            )

            val pVatRate = receiptDetail.vatRate ?: 0.0
            val pDiscountRate = item.discountRate ?: 0.0
            val priceSell = it.priceSell ?: BigDecimal.ZERO
            val quantity = BigDecimal.valueOf(it.quantity ?: 0.0)
            val pVatValue = priceSell.mulPercentMC(BigDecimal.valueOf(pVatRate)).mulMC(quantity)
            val pDiscountValue = priceSell.mulPercentMC(BigDecimal.valueOf(pDiscountRate)).mulMC(quantity)

            val detail = it.toStockDocumentDetail(item.psdId).apply {
                requestQuantity = item.requestQuantity ?: 0.0

                vatRate = pVatRate
                discountRate = pDiscountRate
                unitId = item.unitId
                vatValue = pVatValue

                discountValue = pDiscountValue

                totalPayment =
                    priceSell.mulMC(quantity)
                        .plusMC(pVatValue)
                        .minusMC(pDiscountValue)
                        .coerceAtLeast(BigDecimal.ZERO)
                totalPurchaseValue = priceSell.mulMC(quantity)
            }
            stockDocumentDetailRepository.save(detail)
            stockDocumentPatientRepository.save(
                detail.toStockDocumentPatient(
                    psdDetailId = detail.id,
                    reasonDiscount = item.reasonDiscount,
                    morningDosageFrequencyId = item.morningDosageFrequencyId,
                    morningQtyPerDosage = item.morningQtyPerDosage,
                    noonDosageFrequencyId = item.noonDosageFrequencyId,
                    noonQtyPerDosage = item.noonQtyPerDosage,
                    eveningDosageFrequencyId = item.eveningDosageFrequencyId,
                    eveningQtyPerDosage = item.eveningQtyPerDosage,
                    guideUserText = item.guideUserText,
                    patientId = item.patientId,
                    note = item.note,
                    duringDay = item.duringDay,
                    routeId = item.routeId
                )
            )
            detail
        }

        updateTotalPaymentStockDocument(item.psdId)
        return rs

    }

    fun updateTotalPaymentStockDocument(psdId: UUID): StockDocument {
        return stockDocumentService.getById(psdId).apply {
            paymentValue = stockDocumentDetailService.getAllByPsdId(psdId).fold(BigDecimal.ZERO) { acc, projection ->
                acc.plusMC(projection.getTotalPayment() ?: BigDecimal.ZERO)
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
            this.customerId = patientId
            customerName = request.customerName
            customerPhone = request.customerPhone
            customerGender = request.customerGender
            customerDob = request.customerDob
            customerAddId = request.customerAddId
            customerAddText = request.customerAddText
            customerFulladd = request.customerFulladd
            code = generateCode()
            isReceived = true
            storageOutId = requestUtils.getStorageId()
            date = LocalDate.now()
        }
        //Luu stock document
        return stockDocumentService.save(stockDocument)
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
        val now = LocalDateTime.now()
        val patientId = request.psdIds.firstOrNull()?.let {
            getById(it).patientId
        } ?: return

        val fee = FeePharma.fromPayPresRequest(request).apply {
            feeNumber = feePharmaService.generateCode()
            feePaymentEmp = requestUtils.getEmployeeId()
            feeTime = now.toLocalTime()
            feeDate = now.toLocalDate()
            pid = patientId
        }
        feePharmaService.saveFeePharma(fee)
        val details = mutableListOf<FeePharmaDetail>()
        request.psdIds.forEach { it ->
            val transaction = paymentClient.getPaymentTransactionByStockId(
                it
            ).takeIf { it.status == HttpStatus.OK.value() }?.data ?: throw FeignException(
                "cannotGetPaymentTransaction",
                "Không lấy được dữ liệu giao dịch"
            )
            if (transaction.status != PaymentTransactionStatus.SUCCESS) {
                throw StockDocumentPresException(
                    "transactionNotSuccess",
                    "Giao dịch chưa thành công, không thể hoàn thành thanh toán"
                )
            }

            val stockDocument = stockDocumentService.findByIdDetail(it)
            //Search detail in psd -> map to feeDetail then save
            //Save feePharmaDetailRepository
            val detail = stockDocumentDetailService.getAllByPsdId(
                stockDocument.getId()
            )
            feePharmaService.save(fee.apply {
                registerId = stockDocument.getRegisterId()
                feePaymentVat = detail.sumOf { it.getVatValue() ?: BigDecimal.ZERO }
                feeDiscount = detail.sumOf { it.getDiscountValue() ?: BigDecimal.ZERO }
            })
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
        if (request.isIssueInvoice) {
            saveInvoiceHeader(fee, request, details)
        }

        //TODO: Trường xuất đơn thuốc quốc gia
//        nationalPrescriptionService.pushPrescription()
    }

    private fun saveInvoiceHeader(
        fee: FeePharma,
        request: PayPresRequest,
        details: MutableList<FeePharmaDetail>,
    ) {
        invoiceHelper.createInvoiceHeaderInternalThenPublish(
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
        //Cập nhật đã xuất hóa đơn
        fee.feeStatus = 1
        feePharmaService.save(fee)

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
                    docRef = d.getDocReceiptId()!!,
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
            rs.totalPayment = rs.totalPayment.plusMC(stockDoc.paymentValue ?: BigDecimal.ZERO)
        }

        return rs
    }

    fun createStockDocumentForPres(request: ExamPrescriptionFeignRequest) {
        //Ktra neu co chung tu roi thi khong tao lai nua
        val pres = request.prescriptionId?.let { stockDocumentPresRepository.findFirstByPrescriptionId(it) }
            ?: throw StockDocumentPresException("prescriptionIdNull", "Mã đơn thuốc không được null")
        //Tim chung tu theo id don thuoc, neu co roi thi thoi khong tao nua
        if (stockDocumentService.existById(pres.psdId!!)) throw StockDocumentPresException(
            "stockDocumentExist",
            "Chứng từ đã tồn tại"
        )
        //

        val conclusion = modelMapper.map(request.conclusion, ConclusionFeignRequest::class.java)
        if (conclusion?.storageId == null) {
            throw StockDocumentPresException("storageNotFound", "Không tìm thấy kho cho chứng từ tồn")
        }
        val exam = outPatientClient.getByExamId(request.examId).run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("examNotFound", "Không tìm thấy phiếu khám")
            }
        } ?: throw StockDocumentPresException("examNotFound", "Không tìm thấy phiếu khám")

        val patient = outPatientClient.getById(
            exam.patientId!!
        ).run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("patientNotFound", "Không tìm thấy bệnh nhân")

            }
        } ?: throw StockDocumentPresException("patientNotFound", "Không tìm thấy bệnh nhân")

        val stockDocument = StockDocument(
            purposeId = getPurposeIdByCode(stockDocPurposeCodeBNNT),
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
            date = LocalDate.now()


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
                storageId = stockDocument.storageOutId!!,
                pharmaId = it.getPharmaId()!!,
                batchNumber = it.getBatchNumber()!!,
                removeValue = it.getQuantity()!!,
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

            try {
                storageStockBookingService.booking(
                    pharmaId = it.pharmaId,
                    storageId = it.storageId,
                    batchNumber = it.batchNumber,
                    bookingValue = it.quantity,
                )

            } catch (ex: StorageStockBookingDetailNotEnoughException) {
                ex.printStackTrace()
                return@forEach
            }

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
                        morningDosageFrequencyId = it.morningDosageFrequencyId
                        morningQtyPerDosage = it.morningQtyPerDosage
                        noonDosageFrequencyId = it.noonDosageFrequencyId
                        noonQtyPerDosage = it.noonQtyPerDosage
                        eveningDosageFrequencyId = it.eveningDosageFrequencyId
                        eveningQtyPerDosage = it.eveningQtyPerDosage
                        routeId = it.routeId
                        totalPayment = it.priceSell?.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
                        duringDay = it.duringDay?.toLong()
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

        //Xoa chung tu chi tiet
        val detailIds =
            stockDocumentDetailRepository.findAllByPresDetailIdAndIsDeleted(pharma.presDetailId).mapNotNull {
                it.isDeleted = true
                stockDocumentDetailRepository.save(it)
                storageStockBookingService.removeBooking(
                    pharmaId = it.pharmaId!!,
                    storageId = pharma.storageId,
                    batchNumber = it.batchNumber!!,
                    removeValue = it.quantity!!,
                )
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
        return stockDocumentService.save(stockDocument)

    }

    fun getSummaryDetailByPsdId(psdId: UUID): List<StockPresDetailItemProjection> {
        return stockDocumentDetailRepository.getSummaryDetailByPsdId(psdId)
    }


    private fun savePatient(request: StockPresRequest): UUID? {
        val general = request.general
        return if (general.patientId == null) {
            val patient = CreatePatientDTO(
                fullName = general.customerName,
                phoneNumber = general.customerPhone,
                gender = general.customerGender,
                dateOfBirth = general.customerDob,
                wardId = general.customerAddId,
                address = general.customerAddText,
                fullAddress = general.customerFulladd,
            )
            outPatientClient.createPatient(patient).run {
                if (status == HttpStatus.OK.value() && data != null) {
                    data
                } else {
                    throw FeignException("cannotCreatePatient", "Không thể tạo mới bệnh nhân")
                }
            }!!.id
        } else {
            general.patientId
        }.also {
            general.patientId = it
        }
    }

    private fun saveStockDocument(request: StockPresRequest, presType: PresType): StockDocument {
        val general = request.general
        val purposeCode = when (presType) {
            PresType.RETAIL -> stockDocPurposeCodeBL
            PresType.PRESCRIPTION -> stockDocPurposeCodeBNNT
        }

        val stockDocument = if (general.psdId == null) {
            modelMapper.map(general, StockDocument::class.java).apply {
                purposeId = getPurposeIdByCode(purposeCode)
                patientId = general.patientId
                customerId = general.patientId
                customerName = general.customerName
                customerPhone = general.customerPhone
                customerGender = general.customerGender
                customerDob = general.customerDob
                customerAddId = general.customerAddId
                customerAddText = general.customerAddText
                customerFulladd = general.customerFulladd

                code = generateCode()
                isReceived = true
                storageOutId = requestUtils.getStorageId()
            }
        } else {
            getById(general.psdId).apply {
                this.patientId = patientId
                customerId = patientId
                customerName = general.customerName
                customerPhone = general.customerPhone
                customerGender = general.customerGender
                customerDob = general.customerDob
                customerAddId = general.customerAddId
                customerAddText = general.customerAddText
                customerFulladd = general.customerFulladd
            }
        }
        //Luu stock document
        return stockDocumentService.save(stockDocument)
    }

    fun changeVatDetail(request: ChangeVatDetail): StockDocumentDetail {
        return stockDocumentDetailService.getById(request.psdDetailId).apply {
            if (request.vatRate == vatRate) return this

//            if (request.vatRate != vatRate) {
//                throw StockDocumentPresException("invalid", "Không thể sửa cả tỉ lệ thuế, và giá trị thuế cùng lúc.")
//            }
            val pQuantity = BigDecimal.valueOf(quantity ?: 0.0)

            if (request.vatRate != null) {
                val pVatRate = request.vatRate ?: 0.0
                val pVatValue = totalPurchaseValue?.mulPercentMC(request.vatRate!!) ?: BigDecimal.ZERO
                vatRate = pVatRate
                vatValue = pVatValue ?: BigDecimal.ZERO
                totalPayment =
                    priceSell?.mulMC(pQuantity)
                        ?.plusMC(pVatValue)
                        ?.minusMC(discountValue ?: BigDecimal.ZERO)
                        ?.coerceAtLeast(BigDecimal.ZERO) ?: BigDecimal.ZERO
            } else
                if (request.vatValue != null) {
                    vatRate = 0.0
                    vatValue = request.vatValue
                    totalPayment =
                        priceSell?.mulMC(pQuantity)
                            ?.plusMC(request.vatValue!!)
                            ?.minusMC(discountValue ?: BigDecimal.ZERO)
                            ?.coerceAtLeast(BigDecimal.ZERO) ?: BigDecimal.ZERO
                }

            val patientDetail = stockDocumentPatientService.getByPsdDetailId(request.psdDetailId)

            patientDetail.vatRate = this.vatRate
            patientDetail.vatValue = this.vatValue
            patientDetail.totalPayment = this.totalPayment
            stockDocumentPatientService.save(patientDetail)
            stockDocumentDetailService.save(this)
            updateTotalPaymentStockDocument(this.psdId!!)
        }
    }

    fun getDiscountPrice(
        request: PresDiscountPharmaRequest,
        id: UUID,
    ): DiscountPriceResponse? {
        return when (request.reasonDiscountCode) {
            DiscountReasonCode.PROMOTION_PROGRAM -> {
                val promotions = customerClient.getPromotionPharmas(
                    request.reasonDiscountRef!!, pageable = Pageable.ofSize(Int.MAX_VALUE)
                ).takeIf {
                    it.status == 200
                }?.data?.content
                if (!promotions.isNullOrEmpty()) {
                    val discount = promotions.find { it?.pharmaId == request.pharmaId }
                    //Lấy giá trong DB
                    if (discount != null) {
                        return DiscountPriceResponse(discount.discountRate ?: 0.0)
                    }
                }
                //Nếu không có theo từng thuốc thì theo bậc giảm giá

                if (request.pharmaGroupId == null) return null
                val count = stockDocumentDetailService.getAllByPsdId(id)
                    .count { it.getPharmaGroupId() == request.pharmaGroupId }

                val discountTier = customerClient.getDiscountByPharmaGroupIdAndPromotionIdAndIndex(
                    request.pharmaGroupId!!, request.reasonDiscountRef!!, count + 1
                ).takeIf { it.status == HttpStatus.OK.value() }
                    ?.data ?: 0.0
                DiscountPriceResponse(discountTier, count + 1)
            }

            DiscountReasonCode.VOUCHER -> null
            DiscountReasonCode.MEMBERSHIP_CARD -> null
            DiscountReasonCode.PRICE_POLICY -> null
        }
    }

    fun getStockDocumentByPresCode(presCode: String): StockDocumentProjection? {
        return stockDocumentPresRepository.findStockDocumentByPresCode(SearchStockDocumentPresDTO().apply {
            purposeIds = getPurposeIdsByCodes(
                listOf(
                    stockDocPurposeCodeBL,
                    stockDocPurposeCodeBNNT
                )
            )
            siteId = requestUtils.getSiteId()
            storageId = requestUtils.getStorageId()
            this.presCode = presCode
        })
    }
}