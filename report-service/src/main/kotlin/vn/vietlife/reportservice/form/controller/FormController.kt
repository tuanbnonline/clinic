package vn.vietlife.reportservice.form.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.reportservice.form.payload.RegisterOrderPrintRequest
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.ExaminationReportService
import java.util.*

@RestController
@RequestMapping("/api/v1/print/examination")
class FormController(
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

    @PostMapping("specialist-examination-result/register/{registerId}")
    fun exportSpecialistExaminationResultByRegisterCode(@PathVariable registerId: UUID) =
        examinationReportService.specialistExaminationResultByRegisterId(registerId)
            .toPdfResponse("Kết quả khám chuyên khoa $registerId")

    @PostMapping("examination-result/{examNumber}")
    fun exportExaminationResult(@PathVariable examNumber: String) =
        examinationReportService.examinationResult(examNumber)
            .toPdfResponse("Kết quả khám $examNumber")

    @PostMapping("register-order/{registerOrderNumber}")
    fun exportRegisterOrders(@PathVariable registerOrderNumber: String) =
        examinationReportService.registerOrder(registerOrderNumber, false)
            .toPdfResponse("Phiếu chỉ định dịch vụ $registerOrderNumber")

    @PostMapping("register-order-price/{registerOrderNumber}")
    fun exportRegisterOrderPrice(@PathVariable registerOrderNumber: String) =
        examinationReportService.registerOrder(registerOrderNumber, true)
            .toPdfResponse("Phiếu chỉ định dịch vụ có giá $registerOrderNumber")

    @PostMapping("register-orders")
    fun exportRegisterOrdersPdf(@RequestBody request: RegisterOrderPrintRequest) =
        examinationReportService.registerOrders(request)
            .toPdfResponse("Phiếu chỉ định dịch vụ")

    @PostMapping("exam-prescription-manual/{examId}")
    fun exportExamPrescriptionManual(@PathVariable examId: UUID) =
        examinationReportService.examPrescriptionManual(examId)
            .toPdfResponse("Đơn thuốc kê ngoài")

    @PostMapping("prescription/{examCode}")
    fun exportPrescription(@PathVariable examCode: String) =
        examinationReportService.examPrescriptionForExamination(examCode)
            .toPdfResponse("Đơn thuốc $examCode") //634

    @PostMapping("register-orders-summary")
    fun exportPdfRegisterOrderSummary(@RequestBody registerOrderNumberList: RegisterOrderPrintRequest) =
        examinationReportService.registerOrderSummary(registerOrderNumberList)
            .toPdfResponse("Phiếu chỉ định dịch vụ tổng hợp $registerOrderNumberList")

    @PostMapping("register-order-follow-up-appointment/{examId}")
    fun exportRegisterOrderFollowUpAppointment(@PathVariable examId: UUID) =
        examinationReportService.exportRegisterOrderFollowUpAppointment(examId)
            .toPdfResponse("Phiếu hẹn tái khám")

    @PostMapping("referral-hospitalization/{examNumber}")
    fun exportReferralHospitalization(@PathVariable examNumber: String) =
        examinationReportService.referralHospitalization(examNumber)
            .toPdfResponse("Giấy giới thiệu vào viện")
}