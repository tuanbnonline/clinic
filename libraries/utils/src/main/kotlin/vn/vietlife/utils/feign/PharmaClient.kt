package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.dto.request.ExamPrescriptionFeignRequest
import vn.vietlife.utils.feign.dto.request.StorageBatchUsed
import vn.vietlife.utils.feign.dto.request.pharma.StockDocumentFeignRequest
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "pharma-service")
interface PharmaClient {
    @PostMapping("/api/v1/stock-quantities/remove-used-batch")
    fun removeUsedBatch(@RequestBody usedBatch: List<StorageBatchUsed>): FeignResponse<Void>

    @PostMapping("/api/v1/stock-pres/create-stock-by-pres")
    fun createStockByPres(@RequestBody request: ExamPrescriptionFeignRequest): FeignResponse<Any>

    @PostMapping("/api/v1/stock-documents")
    fun create(@RequestBody body: StockDocumentFeignRequest): FeignResponse<Any>
}