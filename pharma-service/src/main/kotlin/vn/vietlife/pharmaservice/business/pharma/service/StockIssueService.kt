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
import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue.*
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.LackPharmaProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocPurposeProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockIssueDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockissue.*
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
class StockIssueService(
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    i18n: I18n,
    private val storageStockBookingService: StorageStockBookingService,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    stockDocumentDetailService: StockDocumentDetailService,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    private val storageStockQuantityService: StorageStockQuantityService,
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
    fun searchStockIssue(search: SearchStockIssueRequest, pageable: Pageable): Page<StockDocumentProjection> {
        val purposeIds = if (search.purposeId == null) {
            getPurposeOptions().mapNotNull { it.getId() }
        } else {
            listOf(search.purposeId!!)
        }

        return stockDocumentRepository.searchStockIssue(search.apply {
            storageOutIds = storageHelper.getStorageIds()
            storageInIds = storageHelper.getStorageIds()
            siteId = requestUtils.getSiteId()
        }, purposeIds, pageable)
    }

    fun createStockIssue(request: StockIssueRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.PL
            status = StockDocumentStatus.CREATED
        }
        super.save(stockDocument)
        saveAllStockIssueItems(stockDocument.id!!, request)
        return stockDocument
    }

    fun updateStockIssue(id: UUID, request: StockIssueRequest): StockDocument {
        val stockDocument = getById(id).apply {
            date = request.date
            purposeId = request.purposeId
            storageOutId = request.storageOutId
            storageInId = request.storageInId
            pharmaTypeId = request.pharmaTypeId
            note = request.note
            status = StockDocumentStatus.CREATED
            empCreateId = request.empCreateId
            empCreateName = request.empCreateName
        }
        super.save(stockDocument)
        saveAllStockIssueItems(id, request)
        return stockDocument
    }

    override fun getByIdDetail(id: UUID): StockIssueDetailResponse {
        val rs = StockIssueDetailResponse()
        val stockIssue = super.getByIdDetail(id)
        modelMapper.map(stockIssue, rs)
        rs.stockIssueItems = getStockDocDetailByPsdId(id)

        return rs
    }

    fun getStockDocDetailByPsdId(psdId: UUID): List<StockIssueDetailItemProjection> {
        return stockDocumentDetailRepository.getStockIssueDetailItemByPsdId(psdId)
    }


    private fun generateCode(): String {
        val fixCode = "PL"
        val now = LocalDate.now()
        val siteCode = requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = "${jpaUtils.getCurrentSeqByTableName("stock_issue_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_issue_document")
        }
    }

    private fun generateNum(): String {
        return "STOCK_ISSUE_NUM_" + Random.nextUInt()
    }

    private fun saveAllStockIssueItems(psdId: UUID, request: StockIssueRequest) {
        return request.stockIssueDetails.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
            }
//            if (request.status != StockDocumentStatus.DRAFT) {
//                storageStockBookingService.distributeThenBook(
//                    pharmaId = it.pharmaId!!,
//                    storageId = request.storageOutId!!,
//                    bookingValue = it.requestQuantity!!,
//                )
//            }
            detail
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    fun getPurposeOptions(): List<StockDocPurposeProjection> {
        return getPurposeOptionsByCodes(
            listOf(
                StockDocPurpose.PLHC,
                StockDocPurpose.PLTT,
                StockDocPurpose.PLTGN,
                StockDocPurpose.PLTHT,
                StockDocPurpose.PLVT,
                StockDocPurpose.PLTD,
            )
        )
    }

    fun getDistributedPharma(stockRequestId: UUID): StockIssueDistributedPharmaResponse {
        val rs = StockIssueDistributedPharmaResponse()
        val stockIssue = getByIdDetail(stockRequestId)
        modelMapper.map(stockIssue, rs)
        val details = mutableListOf<StockIssueDistributedPharmaDetail>()
        stockIssue.stockIssueItems.forEach {
            val distributed = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
                pharmaId = it.getPharmaId()!!,
                storageId = stockIssue.storageOutId!!,
                quantity = it.getRequestQuantity()!!,
                ignoreBooking = true
            ).map { item ->
                StockIssueDistributedPharmaDetail(
                    storageId = item.storageId,
                    pharmaId = item.pharmaId,
                    pharmaName = it.getPharmaName(),
                    unitId = it.getUnitId(),
                    unitName = it.getUnitName(),
                    batchNumber = item.batchNumber,
                    pricePurchase = item.pricePurchase,
                    priceCost = item.priceCost,
                    quantity = item.quantity,
                    //Số lượng dự trù
                    requestQuantity = it.getRequestQuantity(),
                    expireDate = item.expireDate,
                    stockAmount = it.getStockAmount(),
                    docReceiptId = item.docRef,
                )
            }
            if (distributed.isEmpty()) {
                details.add(
                    StockIssueDistributedPharmaDetail(
                        storageId = stockIssue.storageOutId,
                        pharmaId = it.getPharmaId()!!,
                        pharmaName = it.getPharmaName(),
                        quantity = 0.0,
                        requestQuantity = it.getRequestQuantity(),
                        unitId = it.getUnitId(),
                        unitName = it.getUnitName(),
                        stockAmount = it.getStockAmount(),
                    )
                )
            } else {
                details.addAll(distributed)
            }
        }
        rs.details = details
        return rs
    }

    fun getUnregisterStockWastage(storageId: UUID, pageable: Pageable): Page<StockDocumentProjection> {
        return stockDocumentRepository.searchUnregisterStockWastage(
            storageId, pageable, getPurposeIdByCode(StockDocPurpose.XTH)!!
        )
    }

    fun calculateStockWastage(request: CalculateStockWastageRequest): List<CalculateStockWastageProjection> {
        return stockDocumentRepository.calculateStockWastage(request.stockWastageIds)
    }

    fun getDetailPatientByPharmaIdAndStockWastageIds(request: GetDetailPatientStockWastageRequest): List<DetailPatientStockWastageProjection> {
        return stockDocumentRepository.getDetailPatientByPharmaIdAndStockWastageIds(request)
    }

    fun transfer(id: UUID): StockDocument {
        val stockDocument = getById(id).apply {
            if (status != StockDocumentStatus.CREATED) {
                throw StockDocumentException("statusNotValid", "Trạng thái không hợp lệ, không thể chuyển phiếu")
            }
            status = StockDocumentStatus.WAITING_APPROVE
        }
        super.save(stockDocument)
        return stockDocument
    }

    fun approve(id: UUID, request: ApproveStockIssueRequest): StockDocument {
        val stockDocument = getById(id).apply {
            if (status != StockDocumentStatus.WAITING_APPROVE) {
                throw StockDocumentException("statusNotValid", "Trạng thái không hợp lệ, không thể duyệt")
            }

            //Lưu phê duyệt
            request.items.forEach {
                val detail = stockDocumentDetailService.getById(it.psdDetailId)
                detail.approvedQuantity = it.approvedQuantity
                //Phân lô
                val distributed = bookByApproveItem(this, detail, it.approvedQuantity)
                //Chiếm tồn
                storageStockBookingService.bookingPharmaDistributed(
                    distributed
                )

                val newDetails = distributed.map { item ->
                    detail.clone().apply {
                        this.pharmaId = item.pharmaId
                        this.batchNumber = item.batchNumber
                        this.pricePurchase = item.pricePurchase
                        this.priceCost = item.priceCost
                        this.priceSell = item.priceSell
                        this.docRef = item.docRef
                        this.quantity = item.quantity
                        this.expireDate = item.expireDate
                        this.approvedQuantity = it.approvedQuantity
                    }

                }

                stockDocumentDetailService.saveAll(newDetails)
            }

            status = StockDocumentStatus.WAITING_EXPORT
        }
        super.save(stockDocument)
        return stockDocument
    }

    private fun bookByApproveItem(
        stockDocument: StockDocument,
        item: StockDocumentDetail,
        approvedQuantity: Double,
    ): List<DistributedBatchPharma> {
        val distributed = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
            pharmaId = item.pharmaId!!,
            storageId = stockDocument.storageOutId!!,
            quantity = approvedQuantity,
            allowInsufficientStock = true
        )

        return distributed
    }

    fun updateTemp(id: UUID, request: StockIssueRequest): StockDocument {
        val stockDocument = getById(id).apply {
            date = request.date
            purposeId = request.purposeId
            storageOutId = request.storageOutId
            storageInId = request.storageInId
            pharmaTypeId = request.pharmaTypeId
            note = request.note
            status = request.status
            empCreateId = request.empCreateId
            empCreateName = request.empCreateName
            status = StockDocumentStatus.DRAFT
        }
        super.save(stockDocument)
        saveAllStockIssueItems(id, request)
        return stockDocument
    }

    fun createTemp(request: StockIssueRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.PL
            status = StockDocumentStatus.DRAFT
        }
        super.save(stockDocument)
        saveAllStockIssueItems(stockDocument.id!!, request)
        return stockDocument
    }

    fun reject(id: UUID): StockDocument {
        return getById(id)
    }

    fun getLackTransferPharma(issueId: UUID): List<LackPharmaProjection> {
        return stockDocumentRepository.getIssueLackTransferPharma(issueId)
    }


}