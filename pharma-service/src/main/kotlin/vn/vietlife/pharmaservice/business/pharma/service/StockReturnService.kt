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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockReturn.SearchStockReturnRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockReturn.StockReturnDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockReturnItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockReturn.StockReturnDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDate
import kotlin.random.Random
import kotlin.random.nextUInt

@Service
@Transactional
class StockReturnService(
    i18n: I18n,
    stockDocumentPatientService: StockDocumentPatientService,
    bookingDetailService: StorageStockBookingDetailService,
    private val storageStockBookingService: StorageStockBookingService,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val stockCouncilService: StockCouncilService,
    private val storageStockQuantityService: StorageStockQuantityService,
) : StockDocumentService(
    i18n = i18n,
    stockDocumentPatientService = stockDocumentPatientService,
    bookingDetailService = bookingDetailService,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository
) {
    private final val stockDocPurposeCode = StockDocPurpose.LNTTT

    fun searchStockReturn(search: SearchStockReturnRequest, pageable: Pageable): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockReturn(search.apply { this.purposeId = purposeId }, pageable)
    }


    override fun getByIdDetail(id: Long): StockReturnDetailResponse {
        val rs = StockReturnDetailResponse()
        val stockReturn = super.getByIdDetail(id)
        modelMapper.map(stockReturn, rs)
        rs.returnItems = getStockDocDetailByPsdId(id)
        return rs
    }

    private fun getStockDocDetailByPsdId(psdId: Long): List<StockReturnItemProjection> {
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
        createAllStockReturnItems(stockDocument.id!!, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    private fun createAllStockReturnItems(psdId: Long, request: StockReturnDetailRequest): List<StockDocumentDetail> {
        return saveAllStockReturnItems(psdId, request, isCreate = true)
    }

    private fun updateAllStockReturnItems(psdId: Long, request: StockReturnDetailRequest): List<StockDocumentDetail> {
        return saveAllStockReturnItems(psdId, request, isCreate = false)
    }

    private fun saveAllStockReturnItems(
        psdId: Long,
        request: StockReturnDetailRequest,
        isCreate: Boolean,
    ): List<StockDocumentDetail> {
        return request.stockReturnItems.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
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
            }
            detail
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    fun updateStockReturn(id: Long, request: StockReturnDetailRequest): StockDocument {
        return StockDocument()
    }

    private fun generateCode(): String {
        return "RETURN_CODE_" + Random.nextUInt()
    }

    private fun generateNum(): String {
        return "RETURN_NUM_" + Random.nextUInt()
    }

    fun getAvailableStockReturn(stockNum: String?): List<StockDocumentProjection> {
        val purposeOptions = getPurposeOptionsByCodes(listOf(StockDocPurpose.X01, StockDocPurpose.XBLNT))
        return stockDocumentRepository.getAvailableStockReturn(stockNum, purposeOptions.mapNotNull { it.getId() })
    }
}