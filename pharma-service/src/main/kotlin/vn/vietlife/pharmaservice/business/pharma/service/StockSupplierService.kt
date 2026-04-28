package vn.vietlife.pharmaservice.business.pharma.service


import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier.SearchStockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier.StockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockSupplierDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocksupplier.PharmaLastestSupplyProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocksupplier.StockSupplierDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.request.admin.SaveStoragePharmaFeignRequest
import vn.vietlife.utils.feign.dto.response.PharmaPriceRateFeignResponse
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.number.divMC
import vn.vietlife.utils.number.mulMC
import vn.vietlife.utils.number.plusMC
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class StockSupplierService(
    stockDocumentRepository: StockDocumentRepository,
    i18n: I18n,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    private val stockDocumentDetail: StockDocumentDetailService,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val adminClient: AdminClient,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    jpaUtils: JpaUtils,
    requestUtils: RequestUtils,
    stockDocumentDetailService: StockDocumentDetailService,
    private val pharmaConversionRateHelper: PharmaConversionRateHelper,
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
    //Nhap nha cung cap
    private final val stockDocPurposeNMNCCCode = StockDocPurpose.NMNCC

    //Nhap dieu chuyen co so
    private final val stockDocPurposeNDCCSCode = StockDocPurpose.NDCCS

    fun searchStockSuppliers(search: SearchStockSupplierRequest, pageable: Pageable): Page<StockDocumentProjection> {
        val purposeIds = listOf(stockDocPurposeNMNCCCode, stockDocPurposeNDCCSCode).mapNotNull {
            getPurposeIdByCode(it)
        }
        return stockDocumentRepository.searchStockSupplier(search.apply {
            this.purposeIds = purposeIds
            this.storageIds = storageHelper.getStorageIds()
        }, pageable)
    }

    override fun getByIdDetail(id: UUID): StockSupplierDetailResponse {
        val rs = StockSupplierDetailResponse()
        val stockIssue = super.findByIdDetail(id)
        modelMapper.map(stockIssue, rs)
        rs.items = getStockDocDetailByPsdId(id)

        return rs
    }

    private fun getStockDocDetailByPsdId(id: UUID): List<StockSupplierDetailItemProjection> {
        return stockDocumentDetailRepository.getStockSupplierDetailItemByPsdId(id)
    }

    private fun generateCode(storageId: UUID?): String {
        val now = LocalDate.now()
        val siteCode = requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "PN"
        val seq = jpaUtils.getCurrentSeqByTableName("stock_supplier_document").toString().padStart(3, '0')
        return "${fixCode}.${siteCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_supplier_document")
        }
    }


    fun createStockSupplier(request: StockSupplierRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode(request.storageInId)
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.N
        }
        super.save(stockDocument)
        val purposeTransferSiteId = getPurposeIdByCode(stockDocPurposeNDCCSCode)
        //TODO: kiểm tra lại khi có DB trung tâm
        if (request.status != StockDocumentStatus.DRAFT && request.purposeId == purposeTransferSiteId && request.stockDocumentRef != null) {
            getById(request.stockDocumentRef!!).apply {
                stockDocumentRef = stockDocument.id
                stockDocumentRepository.save(this)
            }
        }
        val details = saveAllStockSupplierItems(stockDocument, request)
        adminClient.saveStoragesPharmaByIds(
            SaveStoragePharmaFeignRequest(
                ids = details.mapNotNull { it.pharmaId },
                storageId = stockDocument.storageInId!!,
                siteId = requestUtils.getSiteId()!!,
            )
        )
        return stockDocument
    }

    fun updateStockSupplier(id: UUID, request: StockSupplierRequest): StockDocument {
        val stockDocument = getById(id).apply {
            date = request.date
            num = request.num
            date = request.date
            pharmaResourceId = request.pharmaResourceId
            invoiceNum = request.invoiceNum
            series = request.series
            primaryStockDocument = request.primaryStockDocument
            primaryStockDocumentDate = request.primaryStockDocumentDate
            supplierId = request.supplierId
            deliveryPersonId = request.deliveryPersonId
            deliveryPerson = request.deliveryPerson

            storageInId = request.storageInId
            goodsReceiverId = request.goodsReceiverId
            goodsReceiver = request.goodsReceiver
            checkerName = request.checkerName
            checkerId = request.checkerId
            approverId = request.approverId
            approverName = request.approverName

            currencyId = request.currencyId
            paymentMethodId = request.paymentMethodId

            pharmaTypeId = request.pharmaTypeId
            purposeId = request.purposeId
            stockDocumentRef = request.stockDocumentRef
            storageOutId = request.storageOutId
            note = request.note
            status = request.status

        }
        super.save(stockDocument)
        val purposeTransferSiteId = getPurposeIdByCode(stockDocPurposeNDCCSCode)
        //TODO: kiểm tra lại khi có DB trung tâm
        if (request.status != StockDocumentStatus.DRAFT && request.purposeId == purposeTransferSiteId && request.stockDocumentRef != null) {
            getById(request.stockDocumentRef!!).apply {
                stockDocumentRef = stockDocument.id
                stockDocumentRepository.save(this)
            }
        }
        saveAllStockSupplierItems(stockDocument, request)
        return stockDocument
    }

    private fun saveAllStockSupplierItems(
        stockDocument: StockDocument,
        request: StockSupplierRequest,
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
        val details = request.stockSupplierDetails.map {
            val priceRate = getPriceRateByPharmaId(it.pharmaId!!, it.pricePurchase)
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
                this.docReceiptId = stockDocument.id
                this.docReceiptDate = stockDocument.date
                this.priceCost = pricePurchase?.mulMC(
                    BigDecimal.ONE
                        .plusMC(BigDecimal(vatRate ?: 0.0).divMC(BigDecimal.valueOf(100)))
                        .plusMC(BigDecimal(otherTaxRate ?: 0.0).divMC(BigDecimal.valueOf(100)))
                )
                this.priceSell =
                    it.priceSell ?: priceCost?.mulMC(BigDecimal.valueOf((100.0 + (priceRate?.rate ?: 0.0)).div(100)))
                this.totalPurchaseValue = pricePurchase?.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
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


    private fun getPriceRateByPharmaId(pharmaId: UUID, price: BigDecimal?): PharmaPriceRateFeignResponse? {
        if (price == null) return null
        val priceRate = adminClient.getPharmaPriceRateByPharma(pharmaId, price).run {
            if (status == 200) {
                if (this.data != null) {
                    this.data
                } else {
                    null
                }
            } else {
                throw FeignException("feignException", "Không lấy được ")
            }
        }
        return priceRate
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
//        val rate = if (mapRate.containsKey(stockDetail.pharmaId)) {
//            mapRate[stockDetail.pharmaId!!]!!
//        } else {
//            val conversionRate = adminClient.getConversionRate(stockDetail.pharmaId!!, stockDetail.unitId!!).run {
//                if (status == HttpStatus.OK.value()) this.data!! else {
//                    throw FeignException("feignException", "Không lấy được quy đổi đơn vị")
//                }
//            }
//            mapRate[stockDetail.pharmaId!!] = conversionRate
//            conversionRate
//        }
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

    override fun completed(
        id: UUID,
        handle: (StockDocument) -> Unit,
    ): StockDocument {
        return super.completed(id, handle = { stockDocument ->
            //Pharma rate map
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

    fun getPharmaLatestSupply(pharmaId: UUID): PharmaLastestSupplyProjection? {
        val purposeId =
            getPurposeIdByCode(stockDocPurposeNMNCCCode)
                ?: throw RuntimeException("Không tìm thấy mục đích chứng từ phiếu nhập nhà cung cấp")
        return stockDocumentDetailService.getPharmaLatestSupply(pharmaId, purposeId)
    }
}