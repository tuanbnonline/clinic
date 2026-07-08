package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.feign.dto.request.ExamPrescriptionFeignRequest
import vn.vietlife.utils.feign.dto.request.PlusStockQuantityFeignRequest
import vn.vietlife.utils.feign.dto.request.StorageBatchUsed
import vn.vietlife.utils.feign.dto.request.pharma.*
import vn.vietlife.utils.feign.dto.response.pharma.FeePharmaFeignResponse
import vn.vietlife.utils.feign.dto.response.pharma.StockDocumentDetailFeignResponse
import vn.vietlife.utils.feign.dto.response.pharma.StockDocumentFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

// P3: pharma-service hợp nhất vào his-core
@FeignClient(name = "his-core", contextId = "pharmaClient")
interface PharmaClient {
    @PostMapping("/api/v1/stock-quantities/remove-used-batch")
    fun removeUsedBatch(@RequestBody usedBatch: List<StorageBatchUsed>): FeignResponse<Void>

    @PostMapping("/api/v1/stock-quantities/plus-stock-quantity")
    fun plusStockQuantity(@RequestBody request: PlusStockQuantityFeignRequest): FeignResponse<Void>

    @PostMapping("/api/v1/stock-pres/create-stock-by-pres")
    fun createStockByPres(@RequestBody request: ExamPrescriptionFeignRequest): FeignResponse<Any>

    @PostMapping("/api/v1/stock-documents")
    fun createStockDocument(@RequestBody body: StockDocumentFeignRequest): FeignResponse<StockDocumentFeignResponse>

    @PostMapping("/api/v1/stock-document-details/create-multiple")
    fun createStockDocumentDetails(@RequestBody body: List<StockDocumentDetailFeignRequest>): FeignResponse<List<StockDocumentDetailFeignResponse>>

    @PostMapping("/api/v1/stock-wastage")
    fun createStockWastage(@RequestBody request: StockWastageFeignRequest): FeignResponse<StockDocumentFeignResponse>

    @PutMapping("/api/v1/stock-quantities/storage-period-beginning")
    fun updateStorageStockQuantity(@RequestBody body: List<StorageStockQuantityFeignRequest>): FeignResponse<Map<String, StockDocumentFeignResponse>>


    @DeleteMapping("/api/v1/stock-pres/declined-pending-preses")
    fun removePendingPres(): FeignResponse<List<Any>?>

    @GetMapping("/api/v1/fee-pharma/by-ids")
    fun getAllFeePharmaByIds(@RequestParam ids: MutableCollection<UUID>): FeignResponse<List<FeePharmaFeignResponse>>


    @PostMapping("/api/v1/stock-pres/add-pharma-to-pres")
    fun addNewPharmaToPres(@RequestBody request: AddNewPharmaFromPresRequest): FeignResponse<Any>

    @DeleteMapping("/api/v1/stock-pres/delete-pharma-from-pres")
    fun deletePharmaFromPres(@RequestBody request: DeletePharmaFromPresRequest): FeignResponse<Any>

    @PostMapping("/api/v1/stock-pres/pay")
    fun payPres(@RequestBody request: PayPresFeignRequest): FeignResponse<Any>

    @PostMapping("/api/v1/stock-wastage/by-test")
    fun createStockWastageByTest(@RequestBody request: StockWastageByTestFeignRequest): FeignResponse<StockDocumentFeignResponse>
}