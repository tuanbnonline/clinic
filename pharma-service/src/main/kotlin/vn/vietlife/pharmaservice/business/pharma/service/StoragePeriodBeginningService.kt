package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.storageperiodbeginning.StockStoragePeriodBeginningItemRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.storageperiodbeginning.StoragePeriodBeginningRequest
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.request.admin.SaveStoragePharmaFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StorageStockQuantityFeignRequest
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.number.divMC
import vn.vietlife.utils.number.mulMC
import vn.vietlife.utils.number.plusMC
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class StoragePeriodBeginningService(
    stockDocumentRepository: StockDocumentRepository,
    i18n: I18n,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    private val stockDocumentService: StockDocumentService,
    private val storageStockQuantityRepository: StorageStockQuantityRepository,
    jpaUtils: JpaUtils,
    requestUtils: RequestUtils,
    stockDocumentDetailService: StockDocumentDetailService,
    private val adminClient: AdminClient,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val pharmaConversionRateHelper: PharmaConversionRateHelper,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
) : StockDocumentService(
    stockDocumentRepository = stockDocumentRepository,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,
    i18n = i18n
) {
    private final val stockDocPurposeNSDDKCode = StockDocPurpose.NSDDK

    fun createStockStoragePeriodBeginning(request: StoragePeriodBeginningRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            date = LocalDate.now()
            type = StockDocumentType.N
            purposeId = getPurposeIdByCode(stockDocPurposeNSDDKCode)
        }
        super.save(stockDocument)
        val details = saveAllStoragePeriodBeginningItems(stockDocument, request)
        adminClient.saveStoragesPharmaByIds(
            SaveStoragePharmaFeignRequest(
                ids = details.mapNotNull { it.pharmaId },
                storageId = stockDocument.storageInId!!,
                siteId = requestUtils.getSiteId()!!,
            )
        )
        return stockDocument
    }


    private fun saveAllStoragePeriodBeginningItems(
        stockDocument: StockDocument,
        request: StoragePeriodBeginningRequest,
    ): List<StockDocumentDetail> {
        //Xoa tất cả detail của chứng từ này
        if (stockDocument.id == null) {
            return emptyList()
        }

        stockDocumentDetailService.deleteAllByPsdId(stockDocument.id!!)
        var totalPurchase = BigDecimal.ZERO
        var totalCost = BigDecimal.ZERO
        var totalVatValue = BigDecimal.ZERO
        var otherTaxValue = BigDecimal.ZERO
        val details = request.details.map {
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
                this.docReceiptId = stockDocument.id
                this.docReceiptDate = stockDocument.date
                this.unitId = it.unitId
                this.priceCost = it.priceCost
                this.priceSell = it.priceSell
                this.pricePurchase = it.pricePurchase
                this.totalPurchaseValue = it.pricePurchase.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
                this.vatValue =
                    totalPurchaseValue?.mulMC(BigDecimal.valueOf(vatRate ?: 0.0))?.divMC(BigDecimal.valueOf(100))
                this.otherTaxValue =
                    totalPurchaseValue?.mulMC(BigDecimal.valueOf(otherTaxRate ?: 0.0))?.divMC(BigDecimal.valueOf(100))
                this.totalCostValue =
                    totalPurchaseValue?.plusMC(vatValue ?: BigDecimal.ZERO)?.plusMC(otherTaxValue ?: BigDecimal.ZERO)
            }
            stockDocumentDetailRepository.save(detail)

            totalPurchase = totalPurchase.add(detail.totalPurchaseValue ?: BigDecimal.ZERO)
            totalCost = totalCost.add(detail.totalCostValue ?: BigDecimal.ZERO)
            totalVatValue = totalVatValue.add(detail.vatValue ?: BigDecimal.ZERO)
            otherTaxValue = otherTaxValue.add(detail.otherTaxValue ?: BigDecimal.ZERO)
            detail
        }
        stockDocument.value = totalPurchase
        stockDocument.paymentValue = totalCost
        stockDocument.vatValue = totalVatValue
        stockDocument.otherTaxValue = otherTaxValue
        stockDocumentRepository.save(stockDocument)

        return details
    }

    override fun completed(
        id: UUID,
        handle: (StockDocument) -> Unit,
    ): StockDocument {
        return super.completed(id, handle = { stockDocument ->
            val pharmaRateMap = mutableMapOf<PharmaConversionRateHelper.ConversionKey, Double>()

            val details = stockDocumentDetailService.getAllDetailByPsdId(id)
            details.forEach {
                addQuantityToStock(
                    stockDocument,
                    it,
                    docRef = stockDocument.id,
                    docDate = stockDocument.date,
                    mapRate = pharmaRateMap
                )
                pharmaTransactionLogService.saveTransactionLogSupplierByDetail(
                    stockDocument,
                    it
                )
            }

        })
    }

    private fun addQuantityToStock(
        stock: StockDocument,
        stockDetail: StockDocumentDetail,
        docRef: UUID?,
        docDate: LocalDate?,
        mapRate: MutableMap<PharmaConversionRateHelper.ConversionKey, Double> = mutableMapOf(),
    ) {
        //Đổi đơn vị
        val rate = pharmaConversionRateHelper.getConversionRate(
            stockDetail.pharmaId!!,
            stockDetail.unitId!!,
            cache = mapRate
        )
        val quantity = rate.times(stockDetail.quantity ?: 0.0)
        val divisor =
            if (rate != 1.0 && quantity > 0.0)
                quantity.toBigDecimal()
            else
                null


        val priceSellItem =
            if (divisor != null)
                stockDetail.priceSell?.divMC(divisor)
            else
                stockDetail.priceSell

        val pricePurchaseItem =
            if (divisor != null)
                stockDetail.pricePurchase?.divMC(divisor)
            else
                stockDetail.pricePurchase

        val priceCostItem =
            if (divisor != null)
                stockDetail.priceCost?.divMC(divisor)
            else
                stockDetail.priceCost
        storageStockQuantityService.save(
            StorageStockQuantity(
                storageId = stock.storageInId,
                pharmaId = stockDetail.pharmaId,
                batchNumber = stockDetail.batchNumber,
                pricePurchase = pricePurchaseItem,
                priceCost = priceCostItem,
                priceSell = priceSellItem,
                docRef = docRef,
                docDate = docDate,
                quantity = quantity,
                expireDate = stockDetail.expireDate,
            )
        )
    }

    //
//    fun getOrCreateStockDocumentForPeriodBeginning(code: String, storageId: UUID): StockDocument {
//        return stockDocumentRepository.getByCodeAndIsActiveAndIsDeleted(code).firstOrNull()
//            ?: stockDocumentRepository.save(
//                StockDocument(
//                    code = code,
//                    date = LocalDate.now(),
//                    storageInId = storageId,
//                    purposeId = stockDocumentService.getPurposeIdByCode(StockDocPurpose.NSDDK)
//                )
//            )
//    }
//
    fun updateStorageStockQuantity(requests: List<StorageStockQuantityFeignRequest>): Map<String, StockDocument> {
        if (requests.isEmpty()) return emptyMap()

        val cachedDocRef = mutableMapOf<String, StockDocument>()

        val groupByDocCode = requests.groupBy { it.docCode }
        //Với mỗi phiếu nhập, tạo hoặc lấy ra nếu đã có ghi vào cachedDocRef
        groupByDocCode.forEach { (docCode, details) ->
            //Tạo phiếu nhập số dư tương tự bên nhập nhà cung cấp...
            val first = details.first()
            val stockDoc = createStockStoragePeriodBeginning(
                StoragePeriodBeginningRequest(
                    storageId = first.storageId,
                    code = docCode,
                    details = details.map {
                        StockStoragePeriodBeginningItemRequest(
                            storageId = it.storageId,
                            pharmaId = it.pharmaId,
                            batchNumber = it.batchNumber,
                            pricePurchase = it.pricePurchase,
                            priceCost = it.priceCost,
                            priceSell = it.priceSell,
                            quantity = it.quantity,
                            expireDate = it.expireDate,
                            unitId = it.unitId
                        )
                    }
                )
            )
            cachedDocRef[docCode] = stockDoc


        }

        return cachedDocRef
    }


}