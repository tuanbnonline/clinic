package vn.vietlife.reportservice.form.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.ExaminationReportService
import vn.vietlife.reportservice.form.service.PharmaReportService

@RestController
@RequestMapping("/api/v1/print")
class FormController(
    private val pharmaReportService: PharmaReportService,
    private val examinationReportService: ExaminationReportService
) {
    @PostMapping("prescription/{prescriptionCode}")
    fun exportPdf(@PathVariable prescriptionCode: String) =
        examinationReportService.registerOrder(prescriptionCode).toPdfResponse("Đơn thuốc $prescriptionCode")

}