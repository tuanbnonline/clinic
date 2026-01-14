package vn.vietlife.utils.feign.pacs

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.feign.config.FeignInvoiceConfig
import vn.vietlife.utils.feign.config.FeignPacsConfig
import vn.vietlife.utils.feign.dto.request.pacs.OrderRequest
import vn.vietlife.utils.feign.dto.response.pacs.OrderResponse
import vn.vietlife.utils.feign.dto.response.pacs.PacsBaseResponse
import java.time.LocalDateTime

@FeignClient(
    name = "PacsFeignClient",
    url = "\${pacs.ris.ip:}",
    configuration = [FeignPacsConfig::class]
)
interface PacsFeignClient {

    @PostMapping(value = ["/ris/{siteID}/his/hl7fhir/ermv1/Bundle"])
    fun createOrder(
        @PathVariable("siteID") siteID: String,
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @DeleteMapping(value = ["/ris/{siteID}/his/hl7fhir/ermv1/Bundle/{id}"])
    fun deleteOrder(
        @PathVariable("siteID") siteID: String,
        @PathVariable("id") id: String,
    ): PacsBaseResponse<OrderResponse>

    @PutMapping(value = ["/ris/{siteID}/his/hl7fhir/ermv1/Bundle"])
    fun updateOrder(
        @PathVariable("siteID") siteID: String,
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @PutMapping(value = ["/ris/{siteID}/his/hl7fhir/ermv1/Patient/{pid}"])
    fun updatePatient(
        @PathVariable("siteID") siteID: String,
        @PathVariable("pid") pid: String,
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @PostMapping(value = ["his-url/Bundle"])
    fun pacsSendResultToHis(
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @PostMapping(value = ["/ris/{siteID}/hisPreview"])
    fun integrateResultsToHis(
        @PathVariable siteID: String,
        @RequestParam("serviceID") serviceID: Long? = null,
        @RequestParam("user") user: String? = null,
        @RequestParam("signature") signature: String? = null,
        @RequestParam("expires") expires: LocalDateTime? = null,
    ): PacsBaseResponse<OrderResponse>

    @GetMapping("/ris/{siteID}/his/viewer")
    fun getLinkViewImage(
        @PathVariable siteID: String,
        @RequestParam("serviceID") serviceID: Long? = null,
        @RequestParam("user") user: String? = null,
        @RequestParam("signature") signature: String? = null,
        @RequestParam("expires") expires: LocalDateTime? = null,
    ): PacsBaseResponse<OrderResponse>

    //pacs lấy danh mục người dùng
    @GetMapping("<HIS-url>/his/api/GetListUser ")
    fun getListUser(): PacsBaseResponse<OrderResponse>

    //pacs lấy danh mục dịch vụ
    @GetMapping("<HIS-url>/his/api/GetListService ")
    fun getListService(): PacsBaseResponse<OrderResponse>

    //pacs lấy danh mục máy chụp
    @GetMapping("<HIS-url>/his/api/GetListModality ")
    fun getListModality(): PacsBaseResponse<OrderResponse>
}