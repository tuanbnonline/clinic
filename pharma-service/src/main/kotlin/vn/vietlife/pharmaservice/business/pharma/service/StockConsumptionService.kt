package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.StockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.random.Random
import kotlin.random.nextUInt

//Phiếu xuất sử dụng
@Service
class StockConsumptionService(
    override val stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    outPatientClient: OutpatientClient,
    override val modelMapper: ModelMapper,
    override val i18n: I18n,
    private val jpaUtils: JpaUtils,
    private val requestUtils: RequestUtils,
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    stockDocumentRepository = stockDocumentRepository,
    outpatientClient = outPatientClient
) {

    private final val stockDocPurposeCode = StockDocPurpose.XSD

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
        super.save(stockDocument)
        saveAllStockConsumptionItems(stockDocument.id!!, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockConsumption(id: UUID, request: StockConsumptionRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.save(stockDocument)
        saveAllStockConsumptionItems(stockDocument.id!!, request)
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

    private fun generateNum(): String {
        return "CLEARANCE_NUM_" + Random.nextUInt()
    }

    private fun saveAllStockConsumptionItems(
        psdId: UUID,
        request: StockConsumptionRequest,
    ): List<StockDocumentDetail> {
        return request.items.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
            }
            if (request.status == StockDocumentStatus.WAITING_EXPORT) {
//                storageStockBookingService.minusStockQuantity(
//                    DistributedBatchPharma(
//                        storageId = request.storageOutId,
//                        pharmaId = it.pharmaId,
//                        batchNumber = it.batchNumber,
//                        quantity = it.quantity,
//                    )
//                )
            }
            detail
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    override fun getByIdDetail(id: UUID): Any {
        return super.getByIdDetail(id)
    }
}