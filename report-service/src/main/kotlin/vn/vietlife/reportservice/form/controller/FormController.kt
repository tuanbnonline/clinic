package vn.vietlife.reportservice.form.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.ExaminationReportService
import vn.vietlife.reportservice.form.service.PharmaReportService
import java.util.*

@RestController
@RequestMapping("/api/v1/print")
class FormController(
    private val pharmaReportService: PharmaReportService,
    private val examinationReportService: ExaminationReportService
) {
    @PostMapping("exam-prescription/{prescriptionCode}")
    fun exportExamPrescription(@PathVariable prescriptionCode: String) =
        examinationReportService.examPrescription(prescriptionCode)
            .toPdfResponse("Đơn thuốc $prescriptionCode")

    @PostMapping("register-prescription/{registerCode}")
    fun exportRegisterPrescription(@PathVariable registerCode: String) =
        examinationReportService.registerPrescription(registerCode)
            .toPdfResponse("Đơn thuốc tổng hợp hồ sơ $registerCode")

    @PostMapping("specialist-examination-result/{examNumber}")
    fun exportSpecialistExaminationResult(@PathVariable examNumber: String) =
        examinationReportService.specialistExaminationResult(examNumber)
            .toPdfResponse("Kết quả khám chuyên khoa $examNumber")

    @PostMapping("examination-result/{examNumber}")
    fun exportExaminationResult(@PathVariable examNumber: String) =
        examinationReportService.examinationResult(examNumber)
            .toPdfResponse("Kết quả khám $examNumber")

    @PostMapping("register-order/{registerOrderNumber}")
    fun exportPdf(@PathVariable registerOrderNumber: String) =
        examinationReportService.registerOrder(registerOrderNumber)
            .toPdfResponse("Phiếu chỉ định dịch vụ $registerOrderNumber")

    @PostMapping("exam-prescription-manual/{examId}")
    fun exportExamPrescriptionManual(@PathVariable examId: UUID) =
        examinationReportService.examPrescriptionManual(examId)
            .toPdfResponse("Đơn thuốc kê ngoài")

}