package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.dto.request.ExamPrescriptionFeignRequest
import vn.vietlife.utils.feign.dto.request.StorageBatchUsed
import vn.vietlife.utils.feign.dto.request.pharma.StockDocumentDetailFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StockDocumentFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StockWastageFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StorageStockQuantityFeignRequest
import vn.vietlife.utils.feign.dto.response.pharma.FeePharmaFeignResponse
import vn.vietlife.utils.feign.dto.response.pharma.StockDocumentDetailFeignResponse
import vn.vietlife.utils.feign.dto.response.pharma.StockDocumentFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@FeignClient(name = "pharma-service")
interface PharmaClient {
    @PostMapping("/api/v1/stock-quantities/remove-used-batch")
    fun removeUsedBatch(@RequestBody usedBatch: List<StorageBatchUsed>): FeignResponse<Void>

    @PostMapping("/api/v1/stock-pres/create-stock-by-pres")
    fun createStockByPres(@RequestBody request: ExamPrescriptionFeignRequest): FeignResponse<Any>

    @PostMapping("/api/v1/stock-documents")
    fun createStockDocument(@RequestBody body: StockDocumentFeignRequest): FeignResponse<StockDocumentFeignResponse>

    @PostMapping("/api/v1/stock-document-details/create-multiple")
    fun createStockDocumentDetails(@RequestBody body: List<StockDocumentDetailFeignRequest>): FeignResponse<List<StockDocumentDetailFeignResponse>>

    @PostMapping("/api/v1/stock-wastage")
    fun createStockWastage(@RequestBody request: StockWastageFeignRequest): FeignResponse<StockDocumentFeignResponse>

    @PutMapping("/api/v1/stock-quantities/storage-period-beginning")
    fun updateStorageStockQuantity(@RequestBody body: List<StorageStockQuantityFeignRequest>): FeignResponse<Void>


    @DeleteMapping("/api/v1/stock-pres/declined-pending-preses")
    fun removePendingPres(): FeignResponse<List<Any>?>

    @GetMapping("/api/v1/fee-pharma/by-ids")
    fun getAllFeePharmaByIds(@RequestParam ids: MutableCollection<UUID>): FeignResponse<List<FeePharmaFeignResponse>>
}