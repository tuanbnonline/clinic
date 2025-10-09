package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier.SearchStockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier.StockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockSupplierDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockSupplier.StockSupplierDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.OutpatientClient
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
    private val jpaUtils: JpaUtils,
    private val requestUtils: RequestUtils,
    private val stockDocumentDetailService: StockDocumentDetailService,
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,
) {
    private final val stockDocPurposeCode = StockDocPurpose.NMNCC

    fun searchStockSuppliers(search: SearchStockSupplierRequest, pageable: Pageable): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockSupplier(search.apply {
            this.purposeId = purposeId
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
        val storageCode = storageId?.let { jpaUtils.getStorageById(it) }?.code
        val seq: Long? = jpaUtils.getCurrentSeqByTableName("stock_supplier_document")
        return "${fixCode}.${siteCode}.${storageCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_supplier_document")
        }
    }


    fun createStockSupplier(request: StockSupplierRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode(request.storageInId)
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.N
            purposeId = getPurposeIdByCode(stockDocPurposeCode)


        }
        super.create(stockDocument)
        saveAllStockSupplierItems(stockDocument, request)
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
            note = request.note
            status = request.status

        }
        super.create(stockDocument)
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
        val details = request.stockSupplierDetails.map {
            val priceRate = getPriceRateByPharmaId(it.pharmaId!!, it.pricePurchase)
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = stockDocument.id
                this.docReceiptId = stockDocument.id
                this.priceCost = pricePurchase?.mulMC(
                    BigDecimal.ONE
                        .plusMC(BigDecimal(vatRate ?: 0.0).divMC(BigDecimal.valueOf(100)))
                        .plusMC(BigDecimal(otherTaxRate ?: 0.0).divMC(BigDecimal.valueOf(100)))
                )
                this.priceSell = priceCost?.mulMC(BigDecimal.valueOf(1.0 + (priceRate?.rate ?: 0.0).div(100)))
                this.totalPurchaseValue = pricePurchase?.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
                this.vatValue =
                    totalPurchaseValue?.mulMC(BigDecimal.valueOf(vatRate ?: 0.0))?.divMC(BigDecimal.valueOf(100))
                this.otherTaxValue =
                    totalPurchaseValue?.mulMC(BigDecimal.valueOf(otherTaxRate ?: 0.0))?.divMC(BigDecimal.valueOf(100))
                this.totalCostValue =
                    totalPurchaseValue?.plusMC(vatValue ?: BigDecimal.ZERO)?.plusMC(otherTaxValue ?: BigDecimal.ZERO)
            }
            stockDocumentDetailRepository.save(detail)
            if (request.status != StockDocumentStatus.DRAFT) {
                addTransactionLog(stockDocument, detail)
                addQuantityToStock(stockDocument, detail, docRef = stockDocument.id, docDate = stockDocument.date)
            }
            totalPurchase = totalPurchase.add(detail.totalPurchaseValue ?: BigDecimal.ZERO)
            totalCost = totalCost.add(detail.totalCostValue ?: BigDecimal.ZERO)
            detail
        }
        stockDocument.value = totalPurchase
        stockDocument.paymentValue = totalCost
        stockDocumentRepository.save(stockDocument)

        return details
    }

    private fun addTransactionLog(stockDocument: StockDocument, detail: StockDocumentDetail): PharmaTransactionLog {
        return pharmaTransactionLogService.saveTransactionLogSupplierByDetail(
            type = PharmaTransactionLogType.RECEIPT,
            stockDocument,
            detail
        )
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
                throw FeignException("feignException", "FeignException")
            }
        }
        return priceRate
    }

    private fun addQuantityToStock(
        stock: StockDocument,
        stockDetail: StockDocumentDetail,
        docRef: UUID?,
        docDate: LocalDate?,
    ) {
        storageStockQuantityService.save(
            StorageStockQuantity(
                storageId = stock.storageInId,
                pharmaId = stockDetail.pharmaId,
                batchNumber = stockDetail.batchNumber,
                pricePurchase = stockDetail.pricePurchase,
                priceCost = stockDetail.priceCost,
                priceSell = stockDetail.priceSell,
                docRef = docRef,
                docDate = docDate,
                quantity = stockDetail.quantity,
                expireDate = stockDetail.expireDate,
            )
        )
    }
}