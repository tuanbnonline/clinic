package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.*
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

    fun updateRegisterOrderExecuting(@RequestParam registerOrderIds: List<UUID>): Any {
        return BaseResponse(registerServiceService.updateRegisterOrderExecuting(registerOrderIds))
    }

    @PostMapping("cancel")
    fun cancelRegisterOrders(@RequestBody registerOrderIds: List<UUID>) =
        BaseResponse(registerServiceService.cancelRegisterOrder(registerOrderIds))
}