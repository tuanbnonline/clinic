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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal.SearchStockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal.StockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDrugDisposalItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockDrugDisposal.StockDrugDisposalDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.number.mulMC
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.random.Random
import kotlin.random.nextUInt

@Service
@Transactional
class StockDrugDisposalService(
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
    private final val stockDocPurposeCode = StockDocPurpose.XH

    fun searchStockDrugDisposal(
        search: SearchStockDrugDisposalRequest,
        pageable: Pageable
    ): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockDrugDisposal(search.apply {
            this.purposeId = purposeId
        }, pageable)
    }


    fun createStockDrugDisposal(request: StockDrugDisposalRequest): StockDocument {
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
        saveAllStockDrugDisposalItems(stockDocument.id!!, request)
            .run { stockDocument.items = this }
        return stockDocument
    }

    fun updateStockDrugDisposal(id: Long, request: StockDrugDisposalRequest): StockDocument {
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
        saveAllStockDrugDisposalItems(id, request).run { stockDocument.items = this }
        return stockDocument
    }

    override fun getByIdDetail(id: Long): StockDrugDisposalDetailResponse {
        val rs = StockDrugDisposalDetailResponse()
        val stockIssue = super.getByIdDetail(id)
        modelMapper.map(stockIssue, rs)
        rs.items = getStockDocDetailByPsdId(id)
        rs.stockCouncils = getStockCouncilByPsdId(id)
        return rs
    }

    fun getStockDocDetailByPsdId(psdId: Long): List<StockDrugDisposalItemProjection> {
        return stockDocumentDetailRepository.getStockDrugDisposalItemByPsdId(psdId)
    }

    fun getStockCouncilByPsdId(psdId: Long): List<StockCouncil> {
        return stockCouncilService.getAllByPsdId(psdId)
    }

    private fun generateCode(): String {
        return "DISPOSAL_CODE_" + Random.nextUInt()
    }

    private fun generateNum(): String {
        return "DISPOSAL_NUM_" + Random.nextUInt()
    }

    private fun saveAllStockDrugDisposalItems(
        psdId: Long,
        request: StockDrugDisposalRequest
    ): List<StockDocumentDetail> {
        return request.items.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
                totalCostValue =
                    if (it.priceCost != null && it.quantity != null) BigDecimal(it.priceCost!!).mulMC(
                        BigDecimal(it.quantity!!)
                    ) else null
            }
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
}