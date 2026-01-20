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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.SearchStockTransferRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.StockTransferDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocktransfer.StockTransferDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.random.Random
import kotlin.random.nextUInt

@Service
@Transactional
class StockTransferService(
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val storageStockBookingService: StorageStockBookingService,
    stockDocumentDetailService: StockDocumentDetailService,
    i18n: I18n,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    private val storageStockQuantityService: StorageStockQuantityService,
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,

    ) {
    private final val stockDocPurposeCode = StockDocPurpose.XNB

    fun searchStockTransfer(search: SearchStockTransferRequest, pageable: Pageable): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockTransfer(search.apply {
            this.purposeId = purposeId
        }, pageable)
    }

    fun createStockTransfer(request: StockTransferDetailRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = LocalDate.now()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.create(stockDocument)
        changeStatusDocRef(request, stockDocument)
        saveAllStockTransferItems(stockDocument, request)
        return stockDocument
    }

    fun updateStockTransfer(id: UUID, request: StockTransferDetailRequest): StockDocument {
        val stockDocument = getById(id).apply {
            storageOutId = request.storageOutId
            storageInId = request.storageInId
            deliveryPersonId = request.deliveryPersonId
            deliveryPerson = request.deliveryPerson
            goodsReceiverId = request.goodsReceiverId
            pharmaTypeId = request.pharmaTypeId
            stockOutForecasts = request.stockOutForecasts
            stockOutRequests = request.stockOutRequests
            stockDocumentRef = request.stockDocumentRef
            status = request.status
        }
        super.create(stockDocument)
        changeStatusDocRef(request, stockDocument)
        saveAllStockTransferItems(stockDocument, request)
        return stockDocument
    }

    private fun changeStatusDocRef(
        request: StockTransferDetailRequest,
        stockDocument: StockDocument,
    ) {
        if (request.stockOutRequests == true) {

            if (stockDocument.stockDocumentRef == null) throw StockDocumentException(
                "DocRefNull",
                "Chứng từ yêu cầu lĩnh null"
            )
        }
        if (request.stockOutForecasts == true) {
            if (stockDocument.stockDocumentRef == null) throw StockDocumentException(
                "DocRefNull",
                "Chứng từ yêu cầu lĩnh null"
            )
        }
    }

    override fun getByIdDetail(id: UUID): StockTransferDetailResponse {
        val rs = StockTransferDetailResponse()
        val stockTransfer = getById(id)
        modelMapper.map(stockTransfer, rs)
        rs.transferItems = getStockDocDetailByPsdId(id)

        return rs
    }

    fun getStockDocDetailByPsdId(psdId: UUID): List<StockTransferDetailItemProjection> {
        return stockDocumentDetailRepository.getStockTransferDetailItemByPsdId(psdId)
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "DC"
        val siteCode = requestUtils.getSiteCode()
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("stock_transfer_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_transfer_document")
        }
    }

    private fun generateNum(): String {
        return "STOCK_TRANSFER_NUM_" + Random.nextUInt()
    }

    //Chỉ lưu thông tin
    private fun saveAllStockTransferItems(stockDocument: StockDocument, request: StockTransferDetailRequest) {
        //Lưu vào detail
        stockDocumentDetailService.deleteAllByPsdId(stockDocument.id!!)

        return request.transferItems.mapNotNull {
            if (it.quantity <= 0 || it.batchNumber == null) return@mapNotNull null
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
            }

            detail
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    fun transfer(id: UUID): Boolean {
        getById(id).apply {
            if (this.status == StockDocumentStatus.WAITING_RECEIVE) {
                throw StockDocumentException("statusInvalid", "Phiếu đã chuyển không thể chuyển lại")
            }
            if (this.status == StockDocumentStatus.COMPLETED) {
                throw StockDocumentException("statusInvalid", "Phiếu đã hoàn thành")
            }

            if (this.status == StockDocumentStatus.CREATED) {
                //Trừ tồn kho luôn
                getDetailByPsdId(id).forEach {
                    storageStockQuantityService.minusStockQuantity(
                        storageId = this.storageOutId!!,
                        pharmaId = it.pharmaId!!,
                        batchNumber = it.batchNumber!!,
                        subtrahend = it.quantity!!,
                        docRef = it.docReceiptId!!,
                    )
                    pharmaTransactionLogService.saveTransactionLogTransferIssueByDetail(
                        stockDocument = this,
                        detail = it,
                    )
                }
                this.status = StockDocumentStatus.WAITING_RECEIVE
                stockDocumentRepository.save(this)
            }
        }
        return true
    }

    fun rejectTransfer(id: UUID): Boolean {
        getById(id).apply {
            if (this.status == StockDocumentStatus.RECEIVE_REJECTED) {
                throw StockDocumentException("statusInvalid", "Phiếu đã từ chối không thể từ chối lại")
            }
            if (this.status == StockDocumentStatus.COMPLETED) {
                throw StockDocumentException("statusInvalid", "Phiếu đã hoàn thành")
            }

            if (this.status == StockDocumentStatus.WAITING_RECEIVE) {
                //Trừ tồn kho luôn
                getDetailByPsdId(id).forEach {
                    storageStockQuantityService.plusStockQuantity(
                        storageId = this.storageOutId!!,
                        pharmaId = it.pharmaId!!,
                        batchNumber = it.batchNumber!!,
                        augment = it.quantity!!,
                        docRef = it.docReceiptId!!,

                        )
                    pharmaTransactionLogService.saveTransactionLogTransferReceiptByDetail(
                        stockDocument = this,
                        detail = it,
                    )
                }
                this.status = StockDocumentStatus.WAITING_RECEIVE
                stockDocumentRepository.save(this)
            }
        }
        return true
    }

    fun receiveTransfer(id: UUID): Boolean {
        getById(id).apply {
            if (this.status == StockDocumentStatus.COMPLETED) {
                throw StockDocumentException("statusInvalid", "Phiếu đã hoàn thành")
            }


            if (this.status == StockDocumentStatus.WAITING_RECEIVE) {
                getDetailByPsdId(id).forEach {

                    storageStockQuantityService.plusStockQuantity(
                        storageId = this.storageInId!!,
                        pharmaId = it.pharmaId!!,
                        batchNumber = it.batchNumber!!,
                        augment = it.quantity!!,
                        docRef = it.docReceiptId!!,

                        )
                    pharmaTransactionLogService.saveTransactionLogTransferReceiptByDetail(
                        stockDocument = this,
                        detail = it,
                    )
                }
                this.status = StockDocumentStatus.COMPLETED
                stockDocumentRepository.save(this)
            }
        }
        return true
    }
}

