package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockconsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockconsumption.StockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockConsumptionItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockconsumption.StockConsumptionDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.number.mulMC
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

//Phiếu xuất sử dụng
@Service
@Transactional
class StockConsumptionService(
    override val stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    outPatientClient: OutpatientClient,
    override val modelMapper: ModelMapper,
    override val i18n: I18n,
    jpaUtils: JpaUtils,
    requestUtils: RequestUtils,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val stockTransactionLogService: PharmaTransactionLogService,
    stockDocumentDetailService: StockDocumentDetailService,
    private val pharmaConversionRateHelper: PharmaConversionRateHelper,
    private val storageHelper: StorageHelper,
) : StockDocumentService(
    stockDocumentRepository = stockDocumentRepository,
    modelMapper = modelMapper,
    outpatientClient = outPatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,
    i18n = i18n,
) {

    private final val stockDocPurposeCode = StockDocPurpose.XSD

    fun findById(id: UUID): StockDocument {
        return stockDocumentRepository.findFirstByIdAndIsDeletedFalse(id)
            ?: throw StockDocumentNotFoundException("notFound", "Không tìm thấy chứng từ dược")
    }

    fun searchStockConsumption(
        searchModel: SearchStockConsumptionRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection> {
        return stockDocumentRepository.searchStockConsumption(searchModel.apply {
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
            storageOutIds = storageHelper.getStorageIds()
            siteId = requestUtils.getSiteId()
        }, pageable)
    }

    fun createStockConsumption(request: StockConsumptionRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.save(stockDocument)
        saveAllStockConsumptionItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockConsumption(id: UUID, request: StockConsumptionRequest): StockDocument {
        val oldEntity = findById(id)
        val stockDocument = request.applyToStockDocument(oldEntity).apply {
            this.id = id
        }
        super.save(stockDocument)
        saveAllStockConsumptionItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument

    }

    private fun generateCode(): String {
        val fixCode = "XSD"
        val now = LocalDate.now()
        val siteCode = requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = "${jpaUtils.getCurrentSeqByTableName("stock_consumption_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_consumption_document")
        }
    }

    private fun saveAllStockConsumptionItems(
        stockDocument: StockDocument,
        request: StockConsumptionRequest,
    ): List<StockDocumentDetail> {
        return request.items.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
                this.totalCostValue = if (priceCost == null || quantity == null) null else this.priceCost!!.mulMC(
                    BigDecimal.valueOf(quantity!!)
                )
            }

            stockDocumentDetailRepository.save(detail)

//            if (request.status == StockDocumentStatus.WAITING_EXPORT) {
//                storageStockQuantityService.minusStockQuantity(
//                    pharmaId = it.pharmaId!!,
//                    docRef = it.docReceiptId,
//                    storageId = stockDocument.storageOutId!!,
//                    batchNumber = it.batchNumber,
//                    subtrahend = it.quantity!!
//                )
//                stockTransactionLogService.saveTransactionLogConsumptionByDetail(
//                    stockConsumption = stockDocument,
//                    detail = detail
//                )
//            }
            detail
        }
    }

    override fun getByIdDetail(id: UUID): Any {
        val rs = StockConsumptionDetailResponse()
        val stockClearance = super.getByIdDetail(id)
        modelMapper.map(stockClearance, rs)
        rs.items = getStockDocDetailByPsdId(id)
        return rs
    }

    private fun getStockDocDetailByPsdId(id: UUID): List<StockConsumptionItemProjection> {
        return stockDocumentDetailRepository.getStockConsumptionDetailItemByPsdId(id)
    }

    override fun completed(
        id: UUID,
        handle: (StockDocument) -> Unit,
    ): StockDocument {
        return super.completed(id, handle = { stockDocument ->
            val details = stockDocumentDetailService.getAllDetailByPsdId(id)
            val mapRate: MutableMap<PharmaConversionRateHelper.ConversionKey, Double> = mutableMapOf()
            if (stockDocument.status == StockDocumentStatus.WAITING_EXPORT) {
                details.forEach {
                    val rate =
                        pharmaConversionRateHelper.getConversionRate(it.pharmaId!!, it.unitId!!, cache = mapRate)
                    storageStockQuantityService.minusStockQuantity(
                        pharmaId = it.pharmaId!!,
                        docRef = it.docReceiptId!!,
                        storageId = stockDocument.storageOutId!!,
                        batchNumber = it.batchNumber!!,
                        subtrahend = it.quantity?.times(rate) ?: 0.0,
                    )
                    stockTransactionLogService.saveTransactionLogConsumptionByDetail(
                        stockConsumption = stockDocument,
                        detail = it
                    )
                }
            }
        })
    }
}