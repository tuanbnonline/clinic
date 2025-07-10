package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockClearance.SearchStockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockClearance.StockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockClearanceItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockClearance.StockClearanceDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDate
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
) : StockDocumentService(
    i18n = i18n,
    stockDocumentPatientService = stockDocumentPatientService,
    bookingDetailService = bookingDetailService,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository
) {
    private final val stockDocPurposeCode = StockDocPurpose.XTL

    fun searchStockClearance(
        search: SearchStockClearanceRequest,
        pageable: Pageable
    ): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockClearance(search.apply {
            this.purposeId = purposeId
        }, pageable)
    }


    fun createStockClearance(request: StockClearanceRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.save(stockDocument)
        //SAVE councils
        stockCouncilService.saveAllCouncilsWithPsdId(
            stockDocument.id!!,
            request.stockCouncils?.map {
                it.psdId = stockDocument.id!!
                it
            } ?: emptyList()
        )
        saveAllStockClearanceItems(stockDocument.id!!, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockClearance(id: Long, request: StockClearanceRequest): StockDocument {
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

        stockCouncilService.saveAllCouncilsWithPsdId(
            stockDocument.id!!,
            request.stockCouncils?.map {
                it.psdId = stockDocument.id!!
                it
            } ?: emptyList()
        ).run { }
        saveAllStockClearanceItems(id, request).run { stockDocument.items = this }
        return stockDocument
    }

    override fun getByIdDetail(id: Long): StockClearanceDetailResponse {
        val rs = StockClearanceDetailResponse()
        val stockClearance = super.getByIdDetail(id)
        modelMapper.map(stockClearance, rs)
        rs.items = getStockDocDetailByPsdId(id)
        rs.stockCouncils = getStockCouncilByPsdId(id)
        return rs
    }

    fun getStockDocDetailByPsdId(psdId: Long): List<StockClearanceItemProjection> {
        return stockDocumentDetailRepository.getStockClearanceItemByPsdId(psdId)
    }

    fun getStockCouncilByPsdId(psdId: Long): List<StockCouncil> {
        return stockCouncilService.getAllByPsdId(psdId)
    }

    private fun generateCode(): String {
        return "CLEARANCE_CODE_" + Random.nextUInt()
    }

    private fun generateNum(): String {
        return "CLEARANCE_NUM_" + Random.nextUInt()
    }

    private fun saveAllStockClearanceItems(
        psdId: Long,
        request: StockClearanceRequest
    ): List<StockDocumentDetail> {
        return request.items.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
            }
            if (request.status == StockDocumentStatus.WAITING_EXPORT) {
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
}