package vn.vietlife.integration.pacs.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.*
import vn.vietlife.pacs.dto.request.OrderRequest
import vn.vietlife.pacs.dto.response.OrderResponse
import vn.vietlife.pacs.dto.response.PacsBaseResponse
import java.time.LocalDateTime


@FeignClient(
    name = "PacsFeignClient",
    contextId = "paraclinicalPacsClient",
    url = "\${integration.pacs.endpoint:}",
)
interface PacsFeignClient {

    @PostMapping(value = ["{risIp}/ris/{siteID}/his/hl7fhir/ermv1/Bundle"])
    fun createOrder(
        @PathVariable("risIp") risIp: String,
        @PathVariable("siteID") siteID: String,
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @DeleteMapping(value = ["{risIp}/ris/{siteID}/his/hl7fhir/ermv1/Bundle/{id}"])
    fun deleteOrder(
        @PathVariable("risIp") risIp: String,
        @PathVariable("siteID") siteID: String,
        @PathVariable("id") id: String,
    ): PacsBaseResponse<OrderResponse>

    @PutMapping(value = ["{risIp}/ris/{siteID}/his/hl7fhir/ermv1/Bundle"])
    fun updateOrder(
        @PathVariable("risIp") risIp: String,
        @PathVariable("siteID") siteID: String,
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @PutMapping(value = ["{risIp}/ris/{siteID}/his/hl7fhir/ermv1/Patient/{pid}"])
    fun updatePatient(
        @PathVariable("risIp") risIp: String,
        @PathVariable("siteID") siteID: String,
        @PathVariable("pid") pid: String,
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @PostMapping(value = ["his-url/Bundle"])
    fun pacsSendResultToHis(
        @RequestBody request: OrderRequest
    ): PacsBaseResponse<OrderResponse>

    @PostMapping(value = ["{risIp}/ris/{siteID}/hisPreview"])
    fun integrateResultsToHis(
        @PathVariable risIp: String,
        @PathVariable siteID: String,
        @RequestParam("serviceID") serviceID: Long? = null,
        @RequestParam("user") user: String? = null,
        @RequestParam("signature") signature: String? = null,
        @RequestParam("expires") expires: LocalDateTime? = null,
    ): PacsBaseResponse<OrderResponse>

    @GetMapping("{risIp}/ris/{siteID}/his/viewer")
    fun getLinkViewImage(
        @PathVariable risIp: String,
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