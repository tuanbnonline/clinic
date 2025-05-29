package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentDetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository

@Service
@Transactional
class StockDocumentSupplierService(
    stockDocumentDetailRepository: StockDocumentDetailRepository,
    modelMapper: ModelMapper,
    i18n: I18n,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val storageStockDocumentService: StockDocumentService
) : StockDocumentDetailService(
    stockDocumentDetailRepository, modelMapper, i18n
) {
    override fun create(body: StockDocumentDetailRequestDTO): StockDocumentDetail {
        val rs = super.create(body)
        //Luu vao bang quantity

        val stockDocument = storageStockDocumentService.getById(body.psdId!!)
        storageStockQuantityService.create(
            StorageStockQuantity(
                storageId = stockDocument.storageInId,
                pharmaId = body.pharmaId,
                batchNumber = body.batchNumber,
                pricePurchase = body.purchasePrice,
                priceCost = body.costPrice,
                quantity = body.quantity,
                expireDate = body.expireDate,
            )
        )
        return rs
    }
}