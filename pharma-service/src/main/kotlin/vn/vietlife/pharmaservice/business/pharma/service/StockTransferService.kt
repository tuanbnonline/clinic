package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.StockTransferDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.StockTransferItemRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDate
import kotlin.random.Random

@Service
@Transactional
class StockTransferService(
    stockDocumentRepository: StockDocumentRepository,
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

    fun searchStockTransfer(search: SearchStockDocumentRequest, pageable: Pageable): Page<StockDocumentProjection> {
        return Page.empty()
    }

    fun createStockTransfer(request: StockTransferDetailRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = LocalDate.now()
            type = StockDocumentType.X
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.create(stockDocument)
        saveAllStockTransferItems(request.transferItems)
        return stockDocument
    }

    fun updateStockTransfer(id: Long, request: StockTransferDetailRequest): Int {
        TODO("Not yet implemented")
    }

    fun getByIdDetail(id: Long): Int {
        TODO("Not yet implemented")
    }

    private fun generateCode(): String {
        return "STOCK_TRANSFER_CODE" + Random.nextInt()
    }

    private fun generateNum(): String {
        return "STOCK_TRANSFER_NUM" + Random.nextInt()
    }

    private fun saveAllStockTransferItems(transferItems: List<StockTransferItemRequest>) {
        transferItems.forEach {

        }
    }

}