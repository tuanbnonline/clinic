package vn.vietlife.pacs.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pacs.service.PacsService
import vn.vietlife.utils.exception.ResponseCode
import vn.vietlife.utils.exception.toErrorCode
import vn.vietlife.utils.feign.dto.request.pacs.OrderRequestSendResult
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/pacs")
class PacsController(
    private val pacsService: PacsService
) {

    @PostMapping("/result")
    fun sendResultFromPacsToHis(@RequestBody request: OrderRequestSendResult): ResponseEntity<BaseResponse<Any?>> {
        return try {
            pacsService.saveResultPacsToHis(request)
            ResponseEntity.ok().body(BaseResponse(data = null))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                BaseResponse(
                    status = HttpStatus.BAD_REQUEST.value(),
                    code = ResponseCode.UNDEFINED.toErrorCode(),
                    message = e.message ?: "Invalid PACS result request"
                )
            )
        }
    }
}