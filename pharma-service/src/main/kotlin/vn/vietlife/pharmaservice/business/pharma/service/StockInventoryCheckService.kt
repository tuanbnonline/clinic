package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockinventorycheck.SearchStockInventoryCheckRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockInventoryCheckItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockinventorycheck.StockInventoryCheckResponse
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.util.*

//Thanh lý
@Service
class StockInventoryCheckService(
    i18n: I18n,
    stockDocumentPatientService: StockDocumentPatientService,
    bookingDetailService: StorageStockBookingDetailService,
    private val storageStockBookingService: StorageStockBookingService,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val stockCouncilService: StockCouncilService,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    stockDocumentDetailService: StockDocumentDetailService,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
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
    //Phieu điều chỉnh giảm kiểm kê
    private final val stockDocPurposeKKGCode = StockDocPurpose.KKG

    //Phieu điều chỉnh tăng kiểm kê
    private final val stockDocPurposeKKTCode = StockDocPurpose.KKT

    fun searchStockInventoryCheck(
        search: SearchStockInventoryCheckRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection> {
        val purposeIds = getPurposeIdsByCodes(listOf(stockDocPurposeKKGCode, stockDocPurposeKKTCode))
        return stockDocumentRepository.searchStockInventoryCheck(search.apply {
            this.purposeIds = purposeIds
            val storageIds = storageHelper.getStorageIds()
            storageOutIds = storageIds
            storageInIds = storageIds
            siteId = requestUtils.getSiteId()
        }, pageable)
    }


    override fun getByIdDetail(id: UUID): StockInventoryCheckResponse {
        val rs = StockInventoryCheckResponse()
        val stockInventoryCheck = super.findByIdDetail(id)
        modelMapper.map(stockInventoryCheck, rs)
        rs.items = getStockDocDetailByPsdId(id)
        return rs
    }


    fun getStockDocDetailByPsdId(psdId: UUID): List<StockInventoryCheckItemProjection> {
        return stockDocumentDetailRepository.getStockInventoryCheckItemByPsdId(psdId)
    }

}