package vn.vietlife.pacs.controller

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pacs.dto.request.OrderRequest
import vn.vietlife.pacs.dto.response.OrderResponse
import vn.vietlife.pacs.service.PacsService

@RestController
@RequestMapping("/api/v1/pacs")
class PacsController(
    val pacsService: PacsService
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @PostMapping("order")
    fun createOrder(@RequestBody request: OrderRequest) : OrderResponse {
        logger.info(request.toString())
        return pacsService.createOrder(request)
    }
}