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
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.StockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockConsumptionItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockConsumption.StockConsumptionDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.OutpatientClient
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


    ) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    stockDocumentRepository = stockDocumentRepository,
    outpatientClient = outPatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,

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
        }, pageable)
    }

    fun createStockConsumption(request: StockConsumptionRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.create(stockDocument)
        saveAllStockConsumptionItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockConsumption(id: UUID, request: StockConsumptionRequest): StockDocument {
        val oldEntity = findById(id)
        val stockDocument = request.applyToStockDocument(oldEntity).apply {
            this.id = id
        }
        super.create(stockDocument)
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

            if (request.status == StockDocumentStatus.WAITING_EXPORT) {
                storageStockQuantityService.minusStockQuantity(
                    pharmaId = it.pharmaId!!,
                    docRef = it.docReceiptId,
                    storageId = stockDocument.storageOutId!!,
                    batchNumber = it.batchNumber,
                    subtrahend = it.quantity!!
                )
                stockTransactionLogService.saveTransactionLogConsumptionByDetail(
                    type = PharmaTransactionLogType.ISSUE,
                    stockConsumption = stockDocument,
                    detail = detail
                )
            }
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
}