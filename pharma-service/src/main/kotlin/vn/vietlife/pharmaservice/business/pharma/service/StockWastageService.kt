package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage.*
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPresRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.common.ParaclinicalClient
import vn.vietlife.utils.feign.dto.request.outpatient.ExamPrescriptionFeignRequest
import vn.vietlife.utils.feign.dto.request.outpatient.ExamPrescriptionFeignResponse
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialUsedFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StockWastageByTestFeignRequest
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.number.mulMC
import vn.vietlife.utils.payload.FeignResponse
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

//Phieu xuat tieu hao
@Service
@Transactional
class StockWastageService(
    override val stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    outPatientClient: OutpatientClient,
    private val paraclinicalClient: ParaclinicalClient,
    override val modelMapper: ModelMapper,
    override val i18n: I18n,
    jpaUtils: JpaUtils,
    requestUtils: RequestUtils,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val stockTransactionLogService: PharmaTransactionLogService,
    stockDocumentDetailService: StockDocumentDetailService,
    private val stockPresRepository: StockDocumentPresRepository,
    private val storageHelper: StorageHelper,
    private val storageStockBookingService: StorageStockBookingService,
) : StockDocumentService(
    stockDocumentRepository = stockDocumentRepository,
    modelMapper = modelMapper,
    outpatientClient = outPatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,
    i18n = i18n
) {
    private final val stockDocPurposeCode = StockDocPurpose.XTH

    fun createStockWastage(request: StockWastageRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.save(stockDocument)
        saveAllStockWastageItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockWastage(id: UUID, request: StockWastageRequest): StockDocument {
        val stockDocument = request.toStockDocument()
        super.save(stockDocument)
        saveAllStockWastageItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument

    }

    private fun generateCode(): String {
        val fixCode = stockDocPurposeCode.generateFixCode
        val now = LocalDate.now()
        val siteCode = requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = "${jpaUtils.getCurrentSeqByTableName("stock_wastage_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_wastage_document")
        }
    }

    private fun saveAllStockWastageItems(
        stockDocument: StockDocument,
        request: StockWastageRequest,
    ): List<StockDocumentDetail> {
        return request.items.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
                this.totalCostValue = if (priceCost == null || quantity == null) null else this.priceCost!!.mulMC(
                    BigDecimal.valueOf(quantity!!)
                )
            }

            stockDocumentDetailRepository.save(detail)

            storageStockQuantityService.minusStockQuantity(
                pharmaId = it.pharmaId!!,
                docRef = it.docReceiptId,
                storageId = stockDocument.storageOutId!!,
                batchNumber = it.batchNumber,
                subtrahend = it.quantity!!
            )
            stockTransactionLogService.saveTransactionLogWastageByDetail(
                stockWastage = stockDocument,
                detail = detail
            )
            detail
        }
    }

    fun searchStockWastage(search: SearchStockWastageRequest, pageable: Pageable): Page<StockDocumentProjection> {
        return stockDocumentRepository.searchStockWastage(search.apply {
            val storageIds = storageHelper.getStorageIds()
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
            storageOutIds = storageIds
            storageOrderIds = storageIds
            siteId = requestUtils.getSiteId()
        }, pageable)
    }

    override fun getByIdDetail(id: UUID): Any {
        return super.getByIdDetail(id)
    }

    fun createByRegisterServices(request: StockWastageRegisterServicesRequest): Long {
        //Kê cho dịch vụ
        request.registerServices.forEach { registerService ->
            //Tao chung tu wastage
            val items = mapToStockWastageItemRequest(request.items)
            //O cho nay neu loi nem ra thong bao luon
            val stockDocument = saveStockWastageByRegisterService(request, items, registerService)

            when (registerService.serviceTypeCode) {
                "KB" -> saveExamPresDetail(registerService, stockDocument, request.items, request)
                else -> saveClsMaterialDetail(registerService, stockDocument, request.items, request)
            }
        }
        return 1
    }

    private fun saveExamPresDetail(
        registerServiceInfo: RegisterServiceInfo,
        stockDocument: StockDocument,
        requestItems: List<StockWastageRegisterServicesItem>,
        request: StockWastageRegisterServicesRequest,
    ): ExamPrescriptionFeignResponse? {
        val items = requestItems.mapTo(mutableListOf()) { it.toExamPrescriptionItem() }
        val request = ExamPrescriptionFeignRequest(
            type = ExamPrescriptionType.CONSUMABLE,
            examId = registerServiceInfo.examId,
            storageId = request.general?.storageId,
            prescriptionDate = LocalDateTime.now(),
            items = items,
        )
        val responsePres = outpatientClient.createExamPresByRegisterService(request)
        val pres = responsePres.takeIf { it.status == HttpStatus.OK.value() }?.data
        stockPresRepository.save(
            StockDocumentPres(
                psdId = stockDocument.id,
                prescriptionId = pres?.id,
                registerId = registerServiceInfo.registerId,
                patientId = registerServiceInfo.patientId,
                examId = registerServiceInfo.examId,
            )
        )
        return pres
    }

    private fun saveClsMaterialDetail(
        registerServiceInfo: RegisterServiceInfo,
        stockDocument: StockDocument,
        requestItems: List<StockWastageRegisterServicesItem>,
        request1: StockWastageRegisterServicesRequest,
    ): FeignResponse<Any> {
        val items = requestItems.mapTo(mutableListOf()) { it.toClsMaterialsUsedItems() }
        return paraclinicalClient.createByClsMaterialsUsedRegisterService(
            ClsMaterialUsedFeignRequest(
                items = items,
                stockDocumentId = stockDocument.id,
                registerServiceId = registerServiceInfo.registerServiceId,
                storageOrderId = stockDocument.storageOutId,
                storageOutId = stockDocument.storageOutId,
                userOrder = requestUtils.getEmployeeId()
            )
        )
    }

    private fun saveStockWastageByRegisterService(
        request: StockWastageRegisterServicesRequest,
        items: List<StockWastageItemRequest>,
        registerService: RegisterServiceInfo,
    ): StockDocument {
        val request = StockWastageRequest(
            storageOutId = request.general?.storageId,
            deliveryPersonId = requestUtils.getEmployeeId(),
            deliveryPerson = requestUtils.getUsername(),
            date = LocalDate.now(),
            pharmaTypeId = request.general?.pharmaTypeId,
            status = StockDocumentStatus.EXPORTED,
            items = items,
            patientId = registerService.patientId,
        )
        return createStockWastage(request)
    }

    private fun mapToStockWastageItemRequest(items: List<StockWastageRegisterServicesItem>): List<StockWastageItemRequest> {
        return items.map {
            StockWastageItemRequest(
                pharmaId = it.pharmaId,
                unitId = it.unit,
                quantity = it.quantity,
                batchNumber = it.batchNumber ?: "",
                expireDate = it.expireDate,
                priceCost = it.priceCost ?: BigDecimal.ZERO,
                pricePurchase = it.pricePurchase ?: BigDecimal.ZERO,
                totalCostValue = (it.pricePurchase ?: BigDecimal.ZERO).multiply(BigDecimal.valueOf(it.quantity ?: 0.0)),
                docReceiptId = it.docReceiptId!!,
                docRef = it.docRef,
                priceSell = it.priceSell,
            )
        }
    }

    fun createStockWastageByTest(request: StockWastageByTestFeignRequest): StockDocument {
        val itemsRequest = mutableListOf<StockWastageItemRequest>()
        val stockWastage = StockWastageRequest(
            date = LocalDate.now(),
            storageOutId = request.storageId,
            patientId = request.patientId,
            deliveryPerson = jpaUtils.getEmployeeByUserId(requestUtils.getUserId()!!)?.name,
            deliveryPersonId = requestUtils.getEmployeeId(),
            items = itemsRequest,
            status = StockDocumentStatus.COMPLETED
        )
        request.items.forEach { item ->
            //Với mỗi thuốc thì phân lô
            val distributed = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
                pharmaId = item.pharmaId,
                storageId = request.storageId,
                quantity = item.quantity,
                ignoreBooking = true,
            )

            val newItems: List<StockWastageItemRequest> = distributed.map {
                StockWastageItemRequest(
                    pharmaId = it.pharmaId,
                    unitId = item.unitId,
                    quantity = it.quantity,
                    quantityBase = item.quantityBase,
                    batchNumber = it.batchNumber,
                    expireDate = it.expireDate,
                    priceCost = it.priceCost ?: BigDecimal.ZERO,
                    pricePurchase = it.pricePurchase ?: BigDecimal.ZERO,
                    docReceiptId = it.docRef!!,
                    priceSell = it.priceSell,
                )
            }
            itemsRequest.addAll(newItems)

        }


        val stockDocument = createStockWastage(stockWastage)
        return stockDocument
    }


}