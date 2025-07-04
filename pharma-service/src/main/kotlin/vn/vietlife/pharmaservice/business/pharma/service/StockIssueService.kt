package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue.SearchStockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue.StockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockIssue.StockIssueDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.*
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDate
import kotlin.random.Random

@Service
@Transactional
class StockIssueService(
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
    fun searchStockIssue(search: SearchStockIssueRequest, pageable: Pageable): Page<StockDocumentProjection> {
//        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockIssue(search, pageable)
    }

    fun createStockIssue(request: StockIssueRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = LocalDate.now()
            type = StockDocumentType.PL
        }
        super.save(stockDocument)
        saveAllStockIssueItems(stockDocument.id!!, request)
        return stockDocument
    }

    fun updateStockIssue(id: Long, request: StockIssueRequest): StockDocument {
        val stockDocument = getById(id).apply {
        }
        super.save(stockDocument)
        saveAllStockIssueItems(id, request)
        return stockDocument
    }

    fun getByIdDetail(id: Long): StockIssueDetailResponse {
        val rs = StockIssueDetailResponse()
        val stockIssue = getById(id)
        modelMapper.map(stockIssue, rs)
        rs.transferItems = emptyList()

        return rs
    }

    private fun generateCode(): String {
        return "STOCK_ISSUE_CODE" + Random.nextInt()
    }

    private fun generateNum(): String {
        return "STOCK_ISSUE_NUM" + Random.nextInt()
    }

    private fun saveAllStockIssueItems(psdId: Long, request: StockIssueRequest) {
        return request.stockIssueDetails.map {
            modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = psdId
            }
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }


    }
}