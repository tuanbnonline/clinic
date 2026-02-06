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
import vn.vietlife.core.constant.pharma.StockForecastStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.SearchStockTransferRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.StockTransferDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.StockTransferItemRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.LackPharmaProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocktransfer.StockTransferDetailResponse
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocktransfer.StockTransferItemResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.stockForecasting.service.StockForecastingDetailService
import vn.vietlife.pharmaservice.business.stockForecasting.service.StockForecastingService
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
    private val stockForecastingService: StockForecastingService,
    private val stockIssueService: StockIssueService,
    private val stockForecastingDetailService: StockForecastingDetailService,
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
        super.save(stockDocument)
        //Thêm thuốc đầu tiên
        val pharma = request.transferItems.firstOrNull()
        pharma?.let {
            addPharma(stockDocument.id!!, it)
        }
//        saveAllStockTransferItems(stockDocument, request)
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
        super.save(stockDocument)
//        saveAllStockTransferItems(stockDocument, request)
        return stockDocument
    }

    //TODO:FIX THIS
    private fun updateStatusDocRef(
        stockTransfer: StockDocument,
    ) {
        val docRef = stockTransfer.stockDocumentRef
        if (stockTransfer.stockOutRequests == true) {
            if (docRef == null) {
                throw StockDocumentException(
                    "DocRefNull",
                    "Chứng từ yêu cầu lĩnh không tồn tại"
                )
            }
            // TODO: Update trạng thái phiếu lĩnh
        }

        if (stockTransfer.stockOutForecasts == true) {
            if (docRef == null) {
                throw StockDocumentException(
                    "DocRefNull",
                    "Phiếu dự trù không tồn tại"
                )
            }

            val forecasting = stockForecastingService.getById(docRef)

            when (stockTransfer.status) {

                StockDocumentStatus.WAITING_RECEIVE -> {
                    forecasting.status = StockForecastStatus.WAITING_EXPORT
                }

                StockDocumentStatus.COMPLETED -> {
                    val lackPharmaSize = getLackPharma(stockTransfer.id!!).size
                    forecasting.status =
                        if (lackPharmaSize > 0)
                            StockForecastStatus.RECEIVED_PARTIAL
                        else
                            StockForecastStatus.COMPLETED
                }

                else -> return
            }

            stockForecastingService.save(forecasting)
        }

    }

    override fun getByIdDetail(id: UUID): StockTransferDetailResponse {
        val rs = StockTransferDetailResponse()
        val stockTransfer = getById(id)
        modelMapper.map(stockTransfer, rs)
        rs.items = getStockDocItemsByPsdId(id, stockTransfer)
        return rs
    }

    private fun getStockDocDetailByPsdId(psdId: UUID): List<StockTransferDetailItemProjection> {
        return stockDocumentDetailRepository.getStockTransferDetailItemByPsdId(psdId)
    }

    fun getStockDocItemsByPsdId(
        psdId: UUID,
        stockTransferParam: StockDocument? = null,
    ): MutableList<StockTransferItemResponse> {
        val items = mutableListOf<StockTransferItemResponse>()
        val stockTransfer = stockTransferParam ?: getById(psdId)

        val transferItems = getStockDocDetailByPsdId(psdId)

        val transferItemGroup = transferItems.groupBy { it.getPharmaId()!! }
        //Moi entry la 1 nhom o tren FE
        //Con phai them cac entry cua phieu du tru nhung khong co trong transfer
        transferItemGroup.forEach { entry ->
            val pharma = entry.value.first()
            items.add(
                StockTransferItemResponse(
                    pharmaId = entry.key,
                    pharmaName = pharma.getPharmaName(),
                    unitId = pharma.getPharmaId(),
                    unitName = pharma.getUnitName(),
                    quantity = entry.value.sumOf { it.getQuantity() ?: 0.0 },
                    details = entry.value,
                    stockAmountOut = storageStockQuantityService.getStorageQuantityByPharmaIdAndStorageId(
                        entry.key,
                        stockTransfer.storageOutId!!
                    )
                )
            )
        }
        stockTransfer.stockDocumentRef?.let { stockDocRef ->
            if (stockTransfer.stockOutForecasts == true) {
                val forecastDetails = stockForecastingService.getByIdDetail(stockDocRef)
                val mapDetailForecast = forecastDetails.details.associateBy { it.getPharmaId()!! }
                val mapPharmaIdProcess = mutableMapOf<UUID, Boolean>()
                //Duyet qua tung thuoc trong item, neu co thi them thong tin, neu khong co thi thoi
                items.forEach {
                    if (mapDetailForecast.containsKey(it.pharmaId)) {
                        it.quantityApproved = mapDetailForecast[it.pharmaId]!!.getQuantityApproved()
                        it.forecastQuantity = mapDetailForecast[it.pharmaId]!!.getQuantity()
                        it.stockAmountIn = mapDetailForecast[it.pharmaId]!!.getStockAmount()
                        //Danh dau la thuoc nay da xu ly

                        mapPharmaIdProcess[it.pharmaId!!] = true
                    }
                }
                //Them nhung thuoc co trong du tru nhung khong co trong detail
                mapDetailForecast.forEach {
                    if (mapPharmaIdProcess.containsKey(it.key)) {
                        return@forEach
                    }
                    items.add(
                        StockTransferItemResponse(
                            pharmaId = it.key,
                            pharmaName = it.value.getPharmaName(),
                            unitId = it.value.getUnitId(),
                            unitName = it.value.getUnitName(),
                            quantity = 0.0,
                            forecastQuantity = it.value.getQuantity() ?: 0.0,
                            quantityApproved = it.value.getQuantityApproved(),
                            stockAmountIn = it.value.getStockAmount(),
                            stockAmountOut = storageStockQuantityService.getStorageQuantityByPharmaIdAndStorageId(
                                it.key,
                                stockTransfer.storageOutId!!
                            ),
                            details = emptyList()
                        )
                    )
                }


            }
            if (stockTransfer.stockOutRequests == true) {
                val requestDetails = stockIssueService.getByIdDetail(stockDocRef)

            }
        }
        return items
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
//    private fun saveAllStockTransferItems(stockDocument: StockDocument, request: StockTransferDetailRequest) {
//        //Lưu vào detail
//        stockDocumentDetailService.deleteAllByPsdId(stockDocument.id!!)
//
//        return request.transferItems.mapNotNull {
//            if (it.quantity <= 0 || it.batchNumber == null) return@mapNotNull null
//            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
//                this.psdId = stockDocument.id
//            }
//
//            detail
//        }.run {
//            stockDocumentDetailRepository.saveAll(this)
//        }
//    }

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
                updateStatusDocRef(this)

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
                this.status = StockDocumentStatus.RECEIVE_REJECTED
                updateStatusDocRef(this)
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
                updateStatusDocRef(this)
                stockDocumentRepository.save(this)
            }
        }
        return true
    }

    fun getLackPharma(id: UUID): List<LackPharmaProjection> {
        val stockTransfer = getById(id)
        val docRef = stockTransfer.stockDocumentRef ?: throw StockDocumentException(
            "stockDocumentRef not found",
            "Không có chứng từ liên kết"
        )
        return when {
            stockTransfer.stockOutForecasts == true -> {
                stockForecastingService.getLackTransferPharma(docRef)
                    .filter { (it.getLackQuantity() ?: 0.0) > 0 }
            }

            stockTransfer.stockOutRequests == true ->
                stockIssueService.getLackTransferPharma(docRef)
                    .filter { (it.getLackQuantity() ?: 0.0) > 0 }

            else -> throw StockDocumentException(
                "stockDocumentRefType not found",
                "Không có loại của chứng từ liên kết"
            )
        }

    }

    fun addPharma(id: UUID, body: StockTransferItemRequest): Boolean {
        //TODO:Ktra nếu đã có dược rồi thì không được thêm nữa
        val stockDocument = getById(id)
        val distributed = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
            pharmaId = body.pharmaId,
            storageId = stockDocument.storageOutId!!,
            quantity = body.quantity,
        )
        //Lưu chi tiết
        val details = distributed.map {
            it.toStockDocumentDetail(id).apply {
                stockAmount = storageStockQuantityService.getStorageQuantityByPharmaIdAndStorageId(
                    it.pharmaId,
                    stockDocument.storageOutId!!
                )
            }
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
        //Lưu booking
        details.forEach {
            storageStockBookingService.booking(
                storageId = stockDocument.storageOutId!!,
                pharmaId = it.pharmaId!!,
                batchNumber = it.batchNumber!!,
                bookingValue = it.quantity!!,
            )
        }

        return true
    }

    fun deletePharma(id: UUID, pharmaId: UUID): Boolean {
        val stockDocument = getById(id)

        //Xóa chi tiết
        val details = stockDocumentDetailService.getAllByPsdIdAndPharmaId(id, pharmaId)
        details.map {
            it.isDeleted = true
            it
        }.run {
            stockDocumentDetailService.saveAll(this)
        }
        //Nhả booking
        details.forEach {
            storageStockBookingService.removeBooking(
                pharmaId = pharmaId,
                storageId = stockDocument.storageOutId!!,
                batchNumber = it.batchNumber!!,
                removeValue = it.quantity!!,
            )
        }
        return true
    }

    fun createTransferFromForecast(stockForecastId: UUID): StockDocument {
        //Cập nhật trạng thái dự trù
        val stockForecast = stockForecastingService.getById(stockForecastId).apply {
            status = StockForecastStatus.WAITING_EXPORT
            stockForecastingService.save(this)
        }
        //Tạo điều chuyển
        val stockTransfer = createStockTransfer(
            request = StockTransferDetailRequest(
                storageInId = stockForecast.storageOrder!!,
                pharmaTypeId = stockForecast.pharmaType!!,
                storageOutId = requestUtils.getStorageId()!!,
                stockOutForecasts = true,
                stockDocumentRef = stockForecast.id,
                status = StockDocumentStatus.CREATED,
            )
        )
        val detailsForecast = stockForecastingDetailService.getAllByStockForecastingId(stockForecastId)

        //Lưu chi tiết điều chuyển
        detailsForecast.forEach { detail ->
            val distributed = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
                pharmaId = detail.pharmaId!!,
                storageId = requestUtils.getStorageId()!!,
                quantity = detail.quantity!!,
                allowInsufficientStock = true,
                allowEmptyBatch = true
            )

            //Chiếm tồn
            distributed.forEach {
                storageStockBookingService.booking(
                    pharmaId = detail.pharmaId!!,
                    batchNumber = it.batchNumber,
                    bookingValue = it.quantity!!,
                    storageId = requestUtils.getStorageId()!!,
                )
            }

            stockDocumentDetailRepository.saveAll(
                distributed.map {
                    it.toStockDocumentDetail(stockTransfer.id!!).apply {
                        this.unitId = detail.unitId
                    }
                }
            )
        }


        return stockTransfer
    }

    fun changeQuantityPharma(id: UUID, request: StockTransferItemRequest): Boolean {
        deletePharma(id, request.pharmaId)
        addPharma(id, request)
        return true
    }


}

