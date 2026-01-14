package vn.vietlife.reportservice.register.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.register.service.RegisterOrderReportService
import java.util.*

@RestController
@RequestMapping("/api/v1/print/register-orders")
class RegisterOrderReportController(
    private val registerOrderReportService: RegisterOrderReportService,
) {
    @PostMapping("/lab/{registerId}")
    fun getRegister(@PathVariable registerId: UUID, @RequestBody registerOrderIds: List<UUID>) =
        registerOrderReportService.exportLabRegisterOrderPdf(registerId, registerOrderIds).toPdfResponse("PhieuDVXN")

}