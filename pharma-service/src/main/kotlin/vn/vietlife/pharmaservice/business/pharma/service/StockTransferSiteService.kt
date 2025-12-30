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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.SearchStockTransferOtherSite
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.SearchStockTransferSiteRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.StockTransferSiteDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferSiteDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocktransfersite.StockTransferSiteDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockTransferSiteRepository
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
class StockTransferSiteService(
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val storageStockBookingService: StorageStockBookingService,
    private val stockTransferSiteRepository: StockTransferSiteRepository,
    stockDocumentDetailService: StockDocumentDetailService,
    i18n: I18n,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,

    ) {
    private final val stockDocPurposeCode = StockDocPurpose.XDCCS

    fun searchStockTransferSite(
        search: SearchStockTransferSiteRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockTransferSite(search.apply {
            this.purposeId = purposeId
        }, pageable)
    }

    fun createStockTransferSite(request: StockTransferSiteDetailRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = LocalDate.now()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.create(stockDocument)
        saveAllStockTransferSiteItems(stockDocument.id!!, request)
        return stockDocument
    }

    fun updateStockTransferSite(id: UUID, request: StockTransferSiteDetailRequest): StockDocument {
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
        saveAllStockTransferSiteItems(id, request)
        return stockDocument
    }

    override fun getByIdDetail(id: UUID): StockTransferSiteDetailResponse {
        val rs = StockTransferSiteDetailResponse()
        val stockTransfer = getById(id)
        modelMapper.map(stockTransfer, rs)
        rs.transferItems = getStockDocDetailByPsdId(id)

        return rs
    }

    fun getStockDocDetailByPsdId(psdId: UUID): List<StockTransferSiteDetailItemProjection> {
        return stockDocumentDetailRepository.getStockTransferSiteDetailItemByPsdId(psdId)
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "DCCS"
        val siteCode = requestUtils.getSiteCode()
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("stock_transfer_site_document")}".padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_transfer_site_document")
        }
    }

    private fun generateNum(): String {
        return "DCCS" + Random.nextUInt()
    }

    private fun saveAllStockTransferSiteItems(psdId: UUID, request: StockTransferSiteDetailRequest) {
        //Lưu vào detail
        //Trừ tồn kho luôn
        return request.transferItems.mapNotNull {
            if (it.quantity <= 0 || it.batchNumber == null) return@mapNotNull null
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
            }
            //Nếu là draft thì không trừ tồn
            if (request.status != StockDocumentStatus.DRAFT) {
                storageStockBookingService.minusStockQuantity(
                    DistributedBatchPharma(
                        storageId = request.storageOutId,
                        pharmaId = it.pharmaId,
                        batchNumber = it.batchNumber,
                        quantity = it.quantity,
                    )
                )
            }
            detail
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    override fun delete(id: UUID): UUID {
        return getById(id).run {
            if (stockDocumentRef != null) {
                throw StockDocumentException("cannotDelete", "Phiếu điều chuyển đã gắn với phiếu nhập, không thể xóa")
            }

            isDeleted = true
            stockDocumentRepository.save(this)
            id
        }
    }

    fun searchStockTransferOtherSite(
        search: SearchStockTransferOtherSite,
        pageable: Pageable,
    ): Page<StockDocumentProjection> {
        return stockDocumentRepository.searchStockTransferOtherSite(search.apply {
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }, pageable)
    }
}

