package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.StockTransferItemRequest
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient
import kotlin.random.Random

@Service
@Transactional
class StockSupplierService(
    stockDocumentRepository: StockDocumentRepository,
    i18n: I18n,
    stockDocumentPatientService: StockDocumentPatientService,
    bookingDetailService: StorageStockBookingDetailService,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
) : StockDocumentService(
    i18n = i18n,
    stockDocumentPatientService = stockDocumentPatientService,
    bookingDetailService = bookingDetailService,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository
) {
    private final val stockDocPurposeCode = StockDocPurpose.NMNCC
    private fun generateCode(): String {
        return "STOCK_SUPPLIER_CODE" + Random.nextInt()
    }

    private fun generateNum(): String {
        return "STOCK_SUPPLIER_NUM" + Random.nextInt()
    }

    private fun saveAllStockTransferItems(transferItems: List<StockTransferItemRequest>) {

    }

}