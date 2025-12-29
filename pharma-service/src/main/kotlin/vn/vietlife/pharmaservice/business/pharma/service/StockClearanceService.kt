package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockclearance.SearchStockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockclearance.StockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockClearanceItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockclearance.StockClearanceDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.random.Random
import kotlin.random.nextUInt

//Thanh lý
@Service
class StockClearanceService(
    i18n: I18n,
    stockDocumentPatientService: StockDocumentPatientService,
    bookingDetailService: StorageStockBookingDetailService,
    private val storageStockBookingService: StorageStockBookingService,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val stockCouncilService: StockCouncilService,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    stockDocumentDetailService: StockDocumentDetailService,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    private val fileClient: FileClient,
    private val pharmaConversionRateHelper: PharmaConversionRateHelper,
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
    private final val stockDocPurposeCode = StockDocPurpose.XTL

    fun searchStockClearance(
        search: SearchStockClearanceRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockClearance(search.apply {
            this.purposeId = purposeId
        }, pageable)
    }


    fun createStockClearance(request: StockClearanceRequest, file: MultipartFile?): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.create(stockDocument)
        //SAVE councils
        stockCouncilService.saveAllCouncilsWithPsdId(
            stockDocument.id!!,
            request.stockCouncils?.map {
                it.psdId = stockDocument.id!!
                it
            } ?: emptyList()
        )
        saveAllStockClearanceItems(stockDocument, request)
            .run { stockDocument.items = this }
        if (file != null) {
            fileClient.uploadLocalSingleFile(
                file,
                stockDocument.id!!,
                ObjectType.STOCK_CLEARANCE
            )
        }

        return stockDocument
    }

    fun updateStockClearance(
        id: UUID,
        request: StockClearanceRequest,
        file: MultipartFile?,
        deleteFile: Boolean,
    ): StockDocument {
        val stockDocument = getById(id).apply {
            storageOutId = request.storageOutId
            deliveryPersonId = request.deliveryPersonId
            deliveryPerson = request.deliveryPerson
            date = request.date
            pharmaTypeId = request.pharmaTypeId
            status = request.status
            note = request.note
        }
        //Save councils
        super.create(stockDocument)
        when (deleteFile) {
            true -> fileClient.deleteByObjectIdAndObjectType(id, ObjectType.STOCK_CLEARANCE)
            false -> if (file != null) fileClient.editSingleFile(
                file,
                id,
                ObjectType.STOCK_CLEARANCE
            )
        }

        stockCouncilService.saveAllCouncilsWithPsdId(
            stockDocument.id!!,
            request.stockCouncils?.map {
                it.psdId = stockDocument.id!!
                it
            } ?: emptyList()
        )
        saveAllStockClearanceItems(stockDocument, request).run { stockDocument.items = this }
        return stockDocument
    }

    override fun getByIdDetail(id: UUID): StockClearanceDetailResponse {
        val rs = StockClearanceDetailResponse()
        val stockClearance = super.getByIdDetail(id)
        modelMapper.map(stockClearance, rs)
        rs.attachment = try {
            fileClient.getByObjectIdAndObjectType(id, ObjectType.STOCK_CLEARANCE).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data?.firstOrNull()
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
        rs.items = getStockDocDetailByPsdId(id)
        rs.stockCouncils = getStockCouncilByPsdId(id)
        return rs
    }

    fun getStockDocDetailByPsdId(psdId: UUID): List<StockClearanceItemProjection> {
        return stockDocumentDetailRepository.getStockClearanceItemByPsdId(psdId)
    }

    fun getStockCouncilByPsdId(psdId: UUID): List<StockCouncil> {
        return stockCouncilService.getAllByPsdId(psdId)
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "XTL"
        val siteCode = requestUtils.getSiteCode()
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("stock_clearance_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_clearance_document")
        }
    }

    private fun generateNum(): String {
        return "CLEARANCE_NUM_" + Random.nextUInt()
    }

    private fun saveAllStockClearanceItems(
        stockDocument: StockDocument,
        request: StockClearanceRequest,
    ): List<StockDocumentDetail> {
        if (stockDocument.status == StockDocumentStatus.EXPORTED) {
            throw StockDocumentException("alreadyExported", "Chứng từ đã xuất không thể lưu")
        }
        stockDocumentDetailService.deleteAllByPsdId(stockDocument.id!!)

        return request.items.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
            }
//            if (request.status == StockDocumentStatus.EXPORTED) {
//                storageStockBookingService.minusStockQuantity(
//                    DistributedBatchPharma(
//                        storageId = request.storageOutId!!,
//                        pharmaId = it.pharmaId!!,
//                        batchNumber = it.batchNumber!!,
//                        quantity = it.quantity,
//                    )
//                )
//                pharmaTransactionLogService.saveTransactionLogDrugDisposalByDetail(
//                    stockDocument = stockDocument,
//                    detail = detail,
//                )
//            }
            detail
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    override fun completed(
        id: UUID,
        handle: (StockDocument) -> Unit,
    ): StockDocument {
        return super.completed(id, handle = { stockDocument ->
            val details = stockDocumentDetailService.getAllDetailByPsdId(id)
            val mapRate: MutableMap<UUID, Double> = mutableMapOf()
            if (stockDocument.status == StockDocumentStatus.WAITING_EXPORT) {
                details.forEach {
                    val rate =
                        pharmaConversionRateHelper.getConversionRate(it.pharmaId!!, it.unitId!!, mapRate)
                    storageStockQuantityService.minusStockQuantity(
                        pharmaId = it.pharmaId!!,
                        docRef = it.docReceiptId!!,
                        storageId = stockDocument.storageOutId!!,
                        batchNumber = it.batchNumber!!,
                        subtrahend = it.quantity?.times(rate) ?: 0.0,
                    )
                    pharmaTransactionLogService.saveTransactionLogDrugDisposalByDetail(
                        stockDocument = stockDocument,
                        detail = it
                    )
                }
            }
        })
    }
}