package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.SearchStockTransferRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.StockTransferDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockTransfer.StockTransferDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDate
import kotlin.random.Random
import kotlin.random.nextUInt

@Service
@Transactional
class StockTransferService(
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val storageStockQuantityService: StorageStockQuantityService,
    i18n: I18n,
    stockDocumentPatientService: StockDocumentPatientService,
    bookingDetailService: StorageStockBookingDetailService,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    private val stockDocumentDetailService: StockDocumentDetailService,
) : StockDocumentService(
    i18n = i18n,
    stockDocumentPatientService = stockDocumentPatientService,
    bookingDetailService = bookingDetailService,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository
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
        saveAllStockTransferItems(stockDocument.id!!, request)
        return stockDocument
    }

    fun updateStockTransfer(id: Long, request: StockTransferDetailRequest): StockDocument {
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
        saveAllStockTransferItems(id, request)
        return stockDocument
    }

    override fun getByIdDetail(id: Long): StockTransferDetailResponse {
        val rs = StockTransferDetailResponse()
        val stockTransfer = getById(id)
        modelMapper.map(stockTransfer, rs)
        rs.transferItems = getStockDocDetailByPsdId(id)

        return rs
    }

    fun getStockDocDetailByPsdId(psdId: Long): List<StockTransferDetailItemProjection> {
        return stockDocumentDetailRepository.getStockTransferDetailItemByPsdId(psdId)
    }

    private fun generateCode(): String {
        return "STOCK_TRANSFER_CODE_" + Random.nextUInt()
    }

    private fun generateNum(): String {
        return "STOCK_TRANSFER_NUM_" + Random.nextUInt()
    }

    private fun saveAllStockTransferItems(psdId: Long, request: StockTransferDetailRequest) {
        //Lưu vào detail
        //Trừ tồn kho luôn
        return request.transferItems.mapNotNull {
            if (it.quantity <= 0 || it.batchNumber == null) return@mapNotNull null
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
            }
            //Nếu là draft thì không trừ tồn
            if (request.status != StockDocumentStatus.DRAFT) {
                storageStockQuantityService.minusStockQuantity(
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
}

