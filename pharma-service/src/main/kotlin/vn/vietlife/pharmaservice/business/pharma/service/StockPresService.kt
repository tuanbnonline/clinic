package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.dto.request.ExportPresRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentPatientRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StorageStockBookingRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.*
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres.StockDocumentRetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres.StockPresDetailItemRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPresPendingProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockPres.StockPresDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPatientRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPresRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.request.*
import vn.vietlife.utils.feign.dto.response.ExamResponse
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse
import vn.vietlife.utils.number.mulMC
import vn.vietlife.utils.string.generateRandomString
import java.math.BigDecimal
import java.util.*

@Service
@Transactional
class StockPresService(
    private val stockDocumentPresRepository: StockDocumentPresRepository,
    override val stockDocumentRepository: StockDocumentRepository,
    val outPatientClient: OutpatientClient,
    override val modelMapper: ModelMapper,
    private val stockDocumentService: StockDocumentService,
    private val stockDocumentDetailService: StockDocumentDetailService,
    private val stockDocumentPatientService: StockDocumentPatientService,
    private val storageStockBookingService: StorageStockBookingService,
    protected val bookingDetailService: StorageStockBookingDetailService,
    private val adminClient: AdminClient,
    override val i18n: I18n,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val stockDocumentPatientRepository: StockDocumentPatientRepository,
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    stockDocumentRepository = stockDocumentRepository,
    outpatientClient = outPatientClient
) {
    private final val stockDocPurposeCode = StockDocPurpose.XBLNT


    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres> {
        return stockDocumentPresRepository.search(search, pageable)
    }

    fun getPresById(id: UUID): StockDocumentPresDTO {
        return StockDocumentPresDTO(
            stockDocumentPresRepository.findById(id)
                .orElseThrow { StockDocumentPresNotFoundException("notFound", "StockDocumentNotFound") }
        )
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

    fun searchPending(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresPendingProjection> {
        return stockDocumentRepository.searchPending(search.apply {
        }, pageable = pageable)
    }


    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): Page<PresPatientSearchProjection> {
        return stockDocumentPresRepository.searchByPatient(search, pageable = pageable)

    }

    fun createTempStockDocument(model: StockDocumentRetailRequestDTO): StockDocument {
        val purpose = adminClient.search(
            CategorySearchModel(
                groupCode = CategoryGroupCode.STOCK_DOC_PURPOSE.code,
                code = StockDocPurpose.XBLNT.code
            ),
            pageable = PageRequest.of(0, 1)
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
        return stockDocumentService.save(
            modelMapper.map(model, StockDocument::class.java).apply {
                this.customerId = patientRs.id
                code = "TEMP_" + generateRandomString(5)
                status = StockDocumentStatus.WAITING_EXPORT
                purposeId = purpose.id!!
                customerCode = patientRs.code
                storageOutId = model.storageOutId
                isReceived = true
            }
        )
    }

    fun createPresDetail(detail: StockDocumentPatientRequestDTO): MutableList<StockDocumentPatientDTO> {

        //Them vao bang booking
        if (detail.pharmaId == null || detail.storageId == null || detail.quantity == null || detail.psdId == null) {
            throw RuntimeException("Đặt thuốc thất bại")
        }
        val psdDetailIds =
            stockDocumentDetailService.deleteByPharmaIdAndPsdId(pharmaId = detail.pharmaId!!, psdId = detail.psdId!!)
        stockDocumentPatientService.deleteByPsdDetailIds(psdDetailIds)

        val createBooking = storageStockBookingService.createBooking(
            detail.psdId!!,
            StorageStockBookingRequestDTO(
                pharmaId = detail.pharmaId!!,
                storageId = detail.storageId,
                bookingValue = detail.quantity!!.toDouble(),
            )
        )
        //Tao stockDocumentDetail,stockDocumentPatient
        //Xoa trong detail nhung pharmaId giong thuoc dang book roi tao lai, tuong tu voi patient
        createBooking.forEach { pharma ->
            val documentDetail = modelMapper.map(detail, StockDocumentDetail::class.java).apply {
                this.batchNumber = pharma.batchNumber
                this.quantity = pharma.quantity
                val payment = this.priceSell?.times(BigDecimal(this.quantity ?: 0.0))
                this.vatValue = payment?.times(BigDecimal(this.vatRate ?: 0.0))?.divide(BigDecimal(100))
                this.discountValue = payment?.times(BigDecimal(this.discountRate ?: 0.0))?.divide(BigDecimal(100))
                this.totalPayment =
                    payment?.plus(this.vatValue ?: BigDecimal.ZERO)?.minus(this.discountValue ?: BigDecimal.ZERO)
            }
            val documentPatient = modelMapper.map(detail, StockDocumentPatient::class.java)
            stockDocumentDetailService.create(documentDetail)
            stockDocumentPatientService.create(documentPatient.apply {
                this.batchNumber = pharma.batchNumber
                this.quantity = pharma.quantity
                this.psdDetailId = documentDetail.id
                val payment = this.priceSell?.times(BigDecimal(this.quantity ?: 0.0))
                this.vatValue = payment?.times(BigDecimal(this.vatRate ?: 0.0))?.divide(BigDecimal(100))
                this.discountValue = payment?.times(BigDecimal(this.discountRate ?: 0.0))?.divide(BigDecimal(100))
                this.totalPayment =
                    payment?.plus(this.vatValue ?: BigDecimal.ZERO)?.minus(this.discountValue ?: BigDecimal.ZERO)
            })
        }

        return createBooking
    }

    fun getByIdDetail(id: UUID, type: PresType): StockDocumentPresDetailDTO {
        return when (type) {
            PresType.RETAIL -> {
                getStockDocumentPresDetailById(id)
            }
        }
    }

    //Tra ve list id don thuoc
    fun searchByPatientId(patientId: UUID, type: PresType): List<UUID> {
        return when (type) {
            PresType.RETAIL -> stockDocumentService.search(
                SearchStockDocumentRequest(
                    customerId = patientId,
                    isActive = true,
                    stockDocPurpose = StockDocPurpose.XBLNT
                ),
                Pageable.unpaged()
            ).content.mapNotNull { it.getId() }
        }
    }

    fun searchDispense(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresPendingProjection> {
        return stockDocumentRepository.searchDispense(search, pageable)
    }

    fun searchDeclined(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresPendingProjection> {
        return stockDocumentRepository.searchDeclined(search, pageable)
    }

    fun getStockDocumentPresDetailById(psdId: UUID): StockDocumentPresDetailDTO {
        val rs = StockDocumentPresDetailDTO(
            psdId = psdId,
        )
        getById(psdId).run {
            val patientInfo = getPatientInfo(this.customerId!!)
            rs.presCode = this.code
            rs.approverId = this.approverId
            rs.approverName = this.approverName
            rs.patientId = this.customerId
            rs.patientName = this.customerName
            rs.patientDob = this.customerDob
            rs.patientAdmAddressId = this.customerAddId
            rs.patientAddress = this.customerAddText
            rs.patientFullAddress = this.customerFulladd
            rs.genderId = this.customerGender
            rs.patientPhoneNumber = this.customerPhone
            rs.pid = patientInfo?.code
        }
        rs.stockDocumentPatients = stockDocumentPatientService.getStockDocumentPatientsByPsdId(psdId)
        return rs
    }

    fun declined(body: DispensePresRequestDTO): StockDocument {
        return when (body.type) {
            PresType.RETAIL -> getById(body.psdId).run {
                isReceived = false
                bookingDetailService.restoreBookingByPatientDeclined(body.psdId)
                stockDocumentRepository.save(this)
            }
        }
    }

    fun unDeclined(body: DispensePresRequestDTO): StockDocument {
        return when (body.type) {
            PresType.RETAIL -> getById(body.psdId).run {
                isReceived = true
                stockDocumentRepository.save(this)
            }
        }
    }

    fun dispense(body: DispensePresRequestDTO): StockDocument {
        // Đổi trạng thái stock document
        //Tru di trong bang stock quantity
        return when (body.type) {
            PresType.RETAIL -> getById(body.psdId).run {
                status = StockDocumentStatus.EXPORTED
                stockDocumentRepository.save(this)
            }
        }
    }

    private fun getPatientInfo(patientId: UUID): PatientFeignResponse? {
        return outpatientClient.getById(patientId).data
    }

    fun createStockByPres(body: ExamPrescriptionFeignRequest): String {
        val conclusion = modelMapper.map(body.conclusion, ConclusionFeignRequest::class.java)
        val exam = outPatientClient.getByExamId(body.examId).run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("examNotFound", "Exam not found")
            }
        }
        val stockDocument = mapToStockDocument(exam!!)
        //Luu chung tu
        stockDocumentRepository.save(stockDocument)

        //TODO: Doạn này với mỗi thuốc phải phân lô
        conclusion.detail?.map {
            val detail = mapToStockDocumentDetail(it)
            //Luu chi tiet chung tu
            stockDocumentDetailRepository.save(detail)
            //Luu chi tiet stock document patient
            stockDocumentPatientService.create(
                StockDocumentPatient(
                    psdDetailId = detail.id,
                    pharmaId = detail.pharmaId,
                    batchNumber = detail.batchNumber,
                    requestQuantity = detail.requestQuantity?.toLong()
                )
            )
        }
        //Luu stockDocumentPres
        stockDocumentPresRepository.save(
            StockDocumentPres(
                psdId = stockDocument.id,
                prescriptionId = body.prescriptionId,
                doctorId = exam.doctorId,
                registerId = exam.registerId,
                patientId = exam.patientId,
                examId = exam.id,
            )
        )
        return "OK"
    }

    private fun mapToStockDocument(exam: ExamResponse): StockDocument {
        return StockDocument()
    }

    private fun mapToStockDocumentDetail(detail: ExamPrescriptionDetailRequest): StockDocumentDetail {
        return StockDocumentDetail()
    }


    fun addMedicine(item: StockPresDetailItemRequest): List<StockDocumentDetail> {
        //Save vao booking
        storageStockBookingService.bookingPharma(
            pharmaId = item.pharmaId,
            storageId = item.storageId,
            quantity = item.quantity
        )
        val batches = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
            pharmaId = item.pharmaId,
            storageId = item.storageId,
            quantity = item.quantity,
        )
        //Luu vao detail
        val rs = batches.map {
            val detail = it.toStockDocumentDetail(item.psdId).apply {
                vatRate = item.vatRate
                vatValue = item.vatValue
                discountRate = item.discountRate
                discountValue = item.discountValue
                totalPayment = it.priceSell?.mulMC(BigDecimal.valueOf(it.quantity ?: 0.0))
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
        return rs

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
                    throw FeignException("cannotCreatePatient", "cannot create patient not found")
                }
            }!!.id
        } else {
            request.patientId
        }
        val stockDocument = modelMapper.map(request, StockDocument::class.java).apply {
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
            this.patientId = patientId
        }
        //Luu stock document
        return stockDocumentService.save(stockDocument)
    }

    fun getDetailById(id: Long): StockPresDetailResponse {
        val rs = StockPresDetailResponse()
        val stockDocument = stockDocumentRepository.findPresByDocumentId(id)
        modelMapper.map(stockDocument, rs)
        rs.items = emptyList()

        return rs
    }


    ///Thanh toan
    fun payPresById(psdId: Long) {
        //


    }

    ///Xuat ban
    fun dispensePresById(psdId: Long) {
        //Tru booking

        //Tru ton

        //Chuyen trang thai
    }
}