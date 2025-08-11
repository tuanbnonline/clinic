package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPresRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient

//Phiếu xuất sử dụng
@Service
class StockConsumptionService(
    private val stockDocumentPresRepository: StockDocumentPresRepository,
    override val stockDocumentRepository: StockDocumentRepository,
    outPatientClient: OutpatientClient,
    override val modelMapper: ModelMapper,
    private val stockDocumentService: StockDocumentService,
    private val stockDocumentDetailService: StockDocumentDetailService,
    private val stockDocumentPatientService: StockDocumentPatientService,
    private val storageStockBookingService: StorageStockBookingService,
    protected val bookingDetailService: StorageStockBookingDetailService,
    override val i18n: I18n,
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    stockDocumentRepository = stockDocumentRepository,
    outpatientClient = outPatientClient
) {
}