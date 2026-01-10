package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/register-order")
class RegisterOrderController(
    private val registerServiceService: RegisterOrderService,
    private val requestUtils: RequestUtils,
) {
    @PutMapping("/status")
    fun updateRegisterOrderExecuting(
        @RequestParam registerOrderId: UUID,
        @RequestBody status: RegisterOrderStatus
    ): Any {
        return BaseResponse(registerServiceService.updateRegisterOrderStatus(registerOrderId, status))
    }

    @PutMapping("/{registerOrderId}/out-service")
    fun updateRegisterOrderSendOut(
        @PathVariable registerOrderId: UUID
    ): Any {
        return BaseResponse(registerServiceService.updateRegisterOrderSendOut(registerOrderId))
    }


    @PostMapping("cancel")
    fun cancelRegisterOrders(@RequestBody registerOrderIds: List<UUID>) =
        BaseResponse(registerServiceService.cancelRegisterOrder(registerOrderIds))

    @PostMapping("split")
    fun splitRegisterOrder(@RequestBody registerServiceIds: List<UUID>) =
        BaseResponse(registerServiceService.splitRegisterOrder(registerServiceIds))
}