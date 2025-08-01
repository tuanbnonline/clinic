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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier.SearchStockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier.StockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.response.PharmaPriceRateFeignResponse
import vn.vietlife.utils.number.mulMC
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.random.Random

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
) : StockDocumentService(
    i18n = i18n,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    stockDocumentRepository = stockDocumentRepository
) {
    private final val stockDocPurposeCode = StockDocPurpose.NMNCC

    fun searchStockSuppliers(search: SearchStockSupplierRequest, pageable: Pageable): Page<StockDocumentProjection> {
        val purposeId = getPurposeIdByCode(stockDocPurposeCode)
        return stockDocumentRepository.searchStockSupplier(search.apply {
            this.purposeId = purposeId
        }, pageable)
    }


    private fun generateCode(): String {
        return "STOCK_SUPPLIER_CODE" + Random.nextInt()
    }

    private fun generateNum(): String {
        return "STOCK_SUPPLIER_NUM" + Random.nextInt()
    }

    fun createStockSupplier(request: StockSupplierRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.N
            purposeId = getPurposeIdByCode(stockDocPurposeCode)
        }
        super.save(stockDocument)
        saveAllStockSupplierItems(stockDocument, request)
        return stockDocument
    }

    fun updateStockSupplier(id: Long, request: StockSupplierRequest): StockDocument {
        val stockDocument = request.toStockDocument().apply {
            code = generateCode()
            num = generateNum()
            date = request.date ?: LocalDate.now()
            type = StockDocumentType.N
        }
        super.save(stockDocument)
        saveAllStockSupplierItems(stockDocument, request)
        return stockDocument
    }

    private fun saveAllStockSupplierItems(
        stockDocument: StockDocument,
        request: StockSupplierRequest,
    ): List<StockDocumentDetail> {
        return request.stockSupplierDetails.map {
            val priceRate = getPriceRateByPharmaId(it.pharmaId!!, it.pricePurchase)
            val detail = modelMapper.map(it, StockDocumentDetail::class.java).apply {
                this.psdId = id
                if (priceRate != null) {
                    this.priceSell = purchasePrice?.mulMC(BigDecimal.valueOf(1.0 + (priceRate.rate ?: 0.0)))
                }
            }

            if (request.status != StockDocumentStatus.DRAFT) {
                addQuantityToStock(stockDocument, detail)
            }
            stockDocumentDetailRepository.save(detail)
        }
    }

    private fun getPriceRateByPharmaId(pharmaId: Long, price: BigDecimal?): PharmaPriceRateFeignResponse? {
        if (price == null) return null
        val priceRate = adminClient.getPharmaPriceRateByPharma(pharmaId, price).run {
            if (status == 200) {
                if (this.data != null) {
                    this.data
                } else {
                    throw FeignException("notFound", "NotFoundFeignException")
                }
            } else {
                throw FeignException("feignException", "FeignException")
            }
        }
        return priceRate
    }

    private fun addQuantityToStock(stock: StockDocument, stockDetail: StockDocumentDetail) {
        storageStockQuantityService.plusQuantityByStorageStock(
            stockDetail.quantity?.toLong() ?: 0,
            StorageStockQuantity(
                storageId = stock.storageInId,
                pharmaId = stockDetail.pharmaId,
                batchNumber = stockDetail.batchNumber,
                pricePurchase = stockDetail.purchasePrice,
                priceCost = stockDetail.costPrice,
                quantity = stockDetail.quantity,
                expireDate = stockDetail.expireDate,
            )
        )
    }
}