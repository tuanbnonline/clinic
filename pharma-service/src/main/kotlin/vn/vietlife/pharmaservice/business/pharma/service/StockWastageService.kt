package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage.*
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.ParaclinicalClient
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialUsedFeignRequest
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.number.mulMC
import vn.vietlife.utils.payload.FeignResponse
import java.math.BigDecimal
import java.time.LocalDate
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
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    stockDocumentRepository = stockDocumentRepository,
    outpatientClient = outPatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,

    ) {
    private final val stockDocPurposeCode = StockDocPurpose.XTH

    fun createStockWastage(request: StockWastageRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.create(stockDocument)
        saveAllStockWastageItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockWastage(id: UUID, request: StockWastageRequest): StockDocument {
        val stockDocument = request.toStockDocument()
        super.create(stockDocument)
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
                this.psdId = psdId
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
                type = PharmaTransactionLogType.ISSUE,
                stockWastage = stockDocument,
                detail = detail
            )
            detail
        }
    }

    fun searchStockWastage(search: SearchStockWastageRequest, pageable: Pageable): Page<StockDocumentProjection> {
        return stockDocumentRepository.searchStockWastage(search.apply {
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }, pageable)
    }

    override fun getByIdDetail(id: UUID): Any {
        return super.getByIdDetail(id)
    }

    fun createByRegisterServices(request: StockWastageRegisterServicesRequest): Long {

        request.registerServices.forEach { registerService ->
            //Tao chung tu wastage
            val items = mapToStockWastageItemRequest(request.items)
            val stockDocument = saveStockWastageByRegisterService(request, items)

            when (registerService.serviceTypeCode) {
                "KB" -> saveExamPresDetail()
                else -> saveClsMaterialDetail()
            }
        }
        return 1
    }

    private fun saveExamPresDetail() {

    }

    private fun saveClsMaterialDetail(): FeignResponse<Any> {
        return paraclinicalClient.createByClsMaterialsUsedRegisterService(ClsMaterialUsedFeignRequest())
    }

    private fun saveStockWastageByRegisterService(
        request: StockWastageRegisterServicesRequest,
        items: List<StockWastageItemRequest>,
    ): StockDocument {
        val request = StockWastageRequest(
            storageOutId = request.general?.storageId,
            deliveryPersonId = requestUtils.getEmployeeId(),
            deliveryPerson = requestUtils.getUsername(),
            date = LocalDate.now(),
            pharmaTypeId = request.general?.pharmaTypeId,
            status = StockDocumentStatus.EXPORTED,
            items = items,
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


    private fun createByRegisterService(
        registerServiceId: UUID,
        general: StockWastageRegisterServicesGeneral,
        item: StockWastageRegisterServicesItem,
    ) {
        //Lưu vào stock document

        //Lưu vào stock document detail

        //Ktra service, nếu là khám bệnh thì/ nếu là cls thì


    }


}