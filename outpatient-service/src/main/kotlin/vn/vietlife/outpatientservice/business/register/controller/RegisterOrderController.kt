package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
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
        @RequestParam registerOrderIds: List<UUID>,
        @RequestBody status: RegisterOrderStatus
    ): Any {
        return BaseResponse(registerServiceService.updateRegisterOrderStatus(registerOrderIds,status))
    }

}