package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockreturn.SearchStockReturnRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockreturn.StockReturnDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockReturnItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockreturn.StockReturnDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.random.Random
import kotlin.random.nextUInt

@Service
@Transactional
class StockReturnService(
    i18n: I18n,
    private val storageStockBookingService: StorageStockBookingService,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    stockDocumentDetailService: StockDocumentDetailService,

    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    private val adminClient: AdminClient,
    private val storageHelper: StorageHelper,
) : StockDocumentService(
    stockDocumentRepository = stockDocumentRepository,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,
    i18n = i18n

) {
    private final val stockDocPurposeCode = StockDocPurpose.LNTTT

    fun searchStockReturn(search: SearchStockReturnRequest, pageable: Pageable): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)

        val storageIds = storageHelper.getStorageIds()
        return stockDocumentRepository.searchStockReturn(search.apply {
            this.purposeId = purposeId
            this.storageOutIds = storageIds
            this.storageInIds = storageIds
            this.siteId = requestUtils.getSiteId()
        }, pageable)
    }


    override fun getByIdDetail(id: UUID): StockReturnDetailResponse {
        val rs = StockReturnDetailResponse()
        val stockReturn = super.getByIdDetail(id)
        modelMapper.map(stockReturn, rs)
        rs.returnItems = getStockDocDetailByPsdId(id)
        return rs
    }

    private fun getStockDocDetailByPsdId(psdId: UUID): List<StockReturnItemProjection> {
        return stockDocumentDetailRepository.getStockReturnDetailItemByPsdId(psdId)
    }


    fun createStockReturn(request: StockReturnDetailRequest): StockDocument {
        val docRef = getById(request.stockDocumentRef!!)


        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.N
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
            storageOutId = docRef.storageOutId
        }
        super.save(stockDocument)
        createAllStockReturnItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    private fun createAllStockReturnItems(
        stockDocument: StockDocument,
        request: StockReturnDetailRequest,
    ): List<StockDocumentDetail> {
        return saveAllStockReturnItems(stockDocument, request, isCreate = true)
    }

    private fun updateAllStockReturnItems(
        stockDocument: StockDocument,
        request: StockReturnDetailRequest,
    ): List<StockDocumentDetail> {
        return saveAllStockReturnItems(stockDocument, request, isCreate = false)
    }

    private fun saveAllStockReturnItems(
        stockDocument: StockDocument,
        request: StockReturnDetailRequest,
        isCreate: Boolean,
    ): List<StockDocumentDetail> {
        return request.stockReturnItems.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
                if (isCreate) {
                    it.id = null
                }
            }
            if (request.status != StockDocumentStatus.DRAFT) {
                storageStockBookingService.addPharma(
                    StorageStockQuantity(
                        pharmaId = it.pharmaId,
                        batchNumber = it.batchNumber,
                        quantity = it.returnQuantity?.toDouble(),
                        storageId = request.storageInId
                    )
                )
                pharmaTransactionLogService.saveTransactionLogDrugDisposalByDetail(
                    stockDocument = stockDocument,
                    detail = detail,
                )
            }
            detail
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    fun updateStockReturn(id: UUID, request: StockReturnDetailRequest): StockDocument {
        val stockDocument = getById(id)
        val docRef = getById(request.stockDocumentRef!!)

        stockDocument.apply {
            date = request.date
            purposeId = request.purposeId
            storageOutId = request.storageOutId
            storageInId = request.storageInId
            pharmaTypeId = request.pharmaTypeId
            status = request.status
            stockDocumentRef = request.stockDocumentRef
            invoiceNum = request.invoiceNum
            series = request.series
            vatRate = request.vatRate
            vatValue = request.vatValue
            otherTaxRate = request.otherTaxRate
            otherTaxValue = request.otherTaxValue
            type = StockDocumentType.N
            storageOutId = docRef.storageOutId
        }

        updateAllStockReturnItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "NHT"
        val siteCode = requestUtils.getSiteCode()
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("stock_return_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_return_document")
        }
    }

    private fun generateNum(): String {
        return "RETURN_NUM_" + Random.nextUInt()
    }

    fun getAvailableStockReturn(stockNum: String?): List<StockDocumentProjection> {
        val purposeOptions = getPurposeOptionsByCodes(listOf(StockDocPurpose.XBBNNT, StockDocPurpose.XBLNT))
        return stockDocumentRepository.getAvailableStockReturn(stockNum, purposeOptions.mapNotNull { it.getId() })
    }
}