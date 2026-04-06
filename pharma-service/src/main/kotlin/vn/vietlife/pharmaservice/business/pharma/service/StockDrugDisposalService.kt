package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockdrugdisposal.SearchStockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockdrugdisposal.StockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDrugDisposalItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockdrugdisposal.StockDrugDisposalDetailResponse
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
import vn.vietlife.utils.number.mulMC
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.random.Random
import kotlin.random.nextUInt

@Service
@Transactional
class StockDrugDisposalService(
    i18n: I18n,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val stockCouncilService: StockCouncilService,
    private val storageStockQuantityService: StorageStockQuantityService,
    stockDocumentDetailService: StockDocumentDetailService,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    private val fileClient: FileClient,
    private val pharmaConversionRateHelper: PharmaConversionRateHelper,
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
    private final val stockDocPurposeCode = StockDocPurpose.XH

    fun searchStockDrugDisposal(
        search: SearchStockDrugDisposalRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockDrugDisposal(search.apply {
            this.purposeId = purposeId
            this.storageOutIds = storageHelper.getStorageIds()
            this.siteId = requestUtils.getSiteId()
        }, pageable)
    }


    fun createStockDrugDisposal(
        request: StockDrugDisposalRequest,
        file: MultipartFile?,
    ): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.save(stockDocument)
        if (file != null) {
            fileClient.uploadLocalSingleFile(
                file,
                stockDocument.id!!,
                ObjectType.STOCK_DRUG_DISPOSAL
            )
        }
        //SAVE councils
        stockCouncilService.saveAllCouncilsWithPsdId(
            stockDocument.id!!,
            request.stockCouncils?.map {
                it.psdId = stockDocument.id!!
                it
            } ?: emptyList()
        )
        saveAllStockDrugDisposalItems(stockDocument, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockDrugDisposal(
        id: UUID,
        request: StockDrugDisposalRequest,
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
        super.save(stockDocument)
        when (deleteFile) {
            true -> fileClient.deleteByObjectIdAndObjectType(stockDocument.id!!, ObjectType.STOCK_DRUG_DISPOSAL)
            false -> if (file != null) fileClient.editSingleFile(
                file,
                stockDocument.id!!,
                ObjectType.STOCK_DRUG_DISPOSAL
            )
        }

        stockCouncilService.saveAllCouncilsWithPsdId(
            stockDocument.id!!,
            request.stockCouncils?.map {
                it.psdId = stockDocument.id!!
                it
            } ?: emptyList()
        )
        saveAllStockDrugDisposalItems(stockDocument, request).run { stockDocument.items = this }
        return stockDocument
    }

    override fun getByIdDetail(id: UUID): StockDrugDisposalDetailResponse {
        val rs = StockDrugDisposalDetailResponse()
        val stockIssue = super.getByIdDetail(id)
        modelMapper.map(stockIssue, rs)
        rs.attachment = try {
            fileClient.getByObjectIdAndObjectType(id, ObjectType.STOCK_DRUG_DISPOSAL).run {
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

    fun getStockDocDetailByPsdId(psdId: UUID): List<StockDrugDisposalItemProjection> {
        return stockDocumentDetailRepository.getStockDrugDisposalItemByPsdId(psdId)
    }

    fun getStockCouncilByPsdId(psdId: UUID): List<StockCouncil> {
        return stockCouncilService.getAllByPsdId(psdId)
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "XH"
        val siteCode = requestUtils.getSiteCode()
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("stock_disposal_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_disposal_document")
        }
    }

    private fun generateNum(): String {
        return "DISPOSAL_NUM_" + Random.nextUInt()
    }

    private fun saveAllStockDrugDisposalItems(
        stockDocument: StockDocument,
        request: StockDrugDisposalRequest,
    ): List<StockDocumentDetail> {
        if (request.status == StockDocumentStatus.COMPLETED || request.status == StockDocumentStatus.EXPORTED) {
            throw StockDocumentException("alreadyExported", "Chứng từ đã xuất không thể lưu")
        }
        stockDocumentDetailService.deleteAllByPsdId(stockDocument.id!!)

        return request.items.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
                totalCostValue =
                    if (it.priceCost != null && it.quantity != null) BigDecimal(it.priceCost!!).mulMC(
                        BigDecimal(it.quantity!!)
                    ) else null
            }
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
            val mapRate: MutableMap<PharmaConversionRateHelper.ConversionKey, Double> = mutableMapOf()
            if (stockDocument.status == StockDocumentStatus.WAITING_EXPORT) {
                details.forEach {
                    val rate =
                        pharmaConversionRateHelper.getConversionRate(it.pharmaId!!, it.unitId!!, cache = mapRate)
                    storageStockQuantityService.minusStockQuantity(
                        storageId = stockDocument.storageOutId!!,
                        pharmaId = it.pharmaId!!,
                        batchNumber = it.batchNumber!!,
                        docRef = it.docReceiptId!!,
                        subtrahend = it.quantity?.times(rate) ?: 0.0,
                    )
                    pharmaTransactionLogService.saveTransactionLogDrugDisposalByDetail(
                        stockDocument = stockDocument,
                        detail = it,
                    )
                }
            }
        })
    }
}