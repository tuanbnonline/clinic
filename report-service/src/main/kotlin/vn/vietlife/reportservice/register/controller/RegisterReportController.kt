package vn.vietlife.reportservice.register.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.register.service.RegisterReportService
import java.util.*

@RestController
@RequestMapping("/api/v1/print/registers")
class RegisterReportController(
    private val registerReportService: RegisterReportService,
) {
    @PostMapping("/{registerId}")
    fun getRegister(@PathVariable registerId: UUID) =
        registerReportService.exportRegisterPdf(registerId).toPdfResponse("PhieuTiepNhan")

}