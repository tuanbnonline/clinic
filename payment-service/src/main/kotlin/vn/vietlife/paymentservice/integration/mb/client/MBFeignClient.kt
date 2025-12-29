package vn.vietlife.paymentservice.integration.mb.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.integration.mb.dto.request.MBCreateQRFeignRequest
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalsNonOTPFeignRequest
import vn.vietlife.paymentservice.integration.mb.dto.response.*
import java.util.*

@FeignClient(
    name = "MbBankClient",
    url = "\${integration.mb.endpoint}",
)
interface MBFeignClient {

    @PostMapping(
        value = ["/oauth2/v1/token"],
        consumes = [MediaType.APPLICATION_FORM_URLENCODED_VALUE]
    )
    fun login(
        @RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String,
        @RequestBody body: Map<String, String> = mapOf("grant_type" to "client_credentials"),
    ): MBLoginFeignResponse


    @PostMapping(value = ["/ms/offus/public/payment-service/payment/v1.0/createqr"])
    fun createQr(
        @RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String,
        @RequestHeader("secretKey") secretKey: String,
        @RequestHeader("ClientMessageId") clientMessageId: UUID,
        @RequestHeader("username") username: String,
        @RequestBody request: MBCreateQRFeignRequest,
    ): MBBaseResponse<MBCreateQRResponse>

    @PostMapping("/ms/offus/public/account-service/tid/v1.0/synchronize")
    fun syncTerminal(
        @RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String,
        @RequestHeader("secretKey") secretKey: String,
        @RequestHeader("ClientMessageId") clientMessageId: UUID,
        @RequestHeader("username") username: String,
        @RequestBody request: MBSyncTerminalsNonOTPFeignRequest,
    ): MBBaseResponse<MBSyncTerminalsResponse>

    @GetMapping("/ms/offus/public/account-service/tid/v1.0/list-tid")
    fun listTerminal(
        @RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String,
        @RequestHeader("secretKey") secretKey: String,
        @RequestHeader("ClientMessageId") clientMessageId: UUID,
        @RequestHeader("username") username: String,
        @RequestParam("page") page: Int? = null,
        @RequestParam("size") size: Int? = null,
        @RequestParam("keyword") keyword: String? = null,
    ): MBBaseResponse<MBTerminalsResponse>

}