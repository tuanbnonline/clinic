package vn.vietlife.pacs.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pacs.service.PacsService
import vn.vietlife.utils.feign.dto.request.pacs.OrderRequestSendResult

@RestController
@RequestMapping("/api/v1/pacs")
class PacsController(
    private val pacsService: PacsService
) {

    @PostMapping("/result")
    fun sendResultFromPacsToHis(@RequestBody request: OrderRequestSendResult): Int {
        return pacsService.saveResultPacsToHis(request)
    }
}