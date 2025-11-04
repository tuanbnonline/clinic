package vn.vietlife.reportservice.form.service

import net.sf.jasperreports.engine.*
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.payload.RegisterOrderPrintRequest
import vn.vietlife.reportservice.form.repository.ExaminationReportRepository
import vn.vietlife.utils.mapper.toMapParams
import java.util.*


@Service
class ExaminationReportService(
    private val categoryReportService: CategoryReportService,
    private val examinationReportRepository: ExaminationReportRepository,
) {
    //Đơn thuốc
    fun examPrescription(prescriptionCode: String): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/exam-prescription.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.site()

        val prescriptionParams = examinationReportRepository
            .findExamPrescriptionInfo(prescriptionCode)
            .toMapParams()
            .toMutableMap()

        val detail = examinationReportRepository
            .findExamPrescriptionDetail(prescriptionCode)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + prescriptionParams), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Gộp Đơn thuốc
    fun registerPrescription(registerCode: String): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/register-prescription.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.site()

        val prescriptionParams = examinationReportRepository
            .findRegisterInfo(registerCode)
            ?.toMapParams()
            ?.toMutableMap()
            ?: mutableMapOf()

        val detail = examinationReportRepository
            .findRegisterPrescriptionDetail(registerCode)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + prescriptionParams), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Kết quả khám
    fun specialistExaminationResult(examNumber: String): ByteArray {
        val jasperTemplate =
            this::class.java.getResourceAsStream("/jasper-templates/specialist-examination-result.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.site()

        //TODO: hướng xử trí lấy từ enum
        val prescriptionParams = examinationReportRepository
            .findSpecialistExaminationResult(examNumber)
            .toMapParams()
            .toMutableMap()

        val jasperPrint =
            JasperFillManager.fillReport(jasperReport, (siteParams + prescriptionParams), JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Kết quả khám tổng hợp
    fun examinationResult(examNumber: String): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/examination-result.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.site()

        //TODO: hướng xử trí lấy từ enum
        val prescriptionParams = examinationReportRepository
            .findExaminationResult(examNumber)
            .toMapParams()
            .toMutableMap()

        val services = mapOf(
            "SERVICES" to examinationReportRepository.findExamServices(examNumber)
        )
        val prescriptionDetail = mapOf(
            "PRESCRIPTION_DETAIL" to examinationReportRepository.findExamPrescriptionDetailByExam(examNumber),
        )

        val jasperPrint =
            JasperFillManager.fillReport(
                jasperReport,
                (siteParams + prescriptionParams + services + prescriptionDetail),
                JREmptyDataSource()
            )
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Phiếu chỉ định dịch vụ
    fun registerOrder(registerOrderNumber: String): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/register-order.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.site()

        val registerOrderParams = examinationReportRepository
            .findRegisterOrderInfo(registerOrderNumber)
            ?.toMapParams()
            ?.toMutableMap()
            ?: mutableMapOf()

        val services = examinationReportRepository
            .findRegisterOrderServices(registerOrderNumber)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(services)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + registerOrderParams), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Đơn thuốc kê tay
    fun examPrescriptionManual(examId: UUID): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/exam-prescription-manual.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.site()

        val prescriptionParams = examinationReportRepository
            .findRegisterPrescriptionManual(examId)
            ?.toMapParams()
            ?.toMutableMap()
            ?: mutableMapOf()

        val detail = examinationReportRepository
            .findExamPrescriptionManualDetail(examId)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + prescriptionParams), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun registerOrders(request: RegisterOrderPrintRequest): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/register-order.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)
        val siteParams = categoryReportService.site()
        val logo = javaClass.getResourceAsStream("/assets/logo-vietlife-clinic.png")?.readAllBytes()
        var mergedPrint: JasperPrint? = null

        request.registerOrderNumbers.forEachIndexed { _, registerOrderNumber ->

            // Lấy thông tin phiếu đăng ký khám
            val registerOrderParams = examinationReportRepository
                .findRegisterOrderInfo(registerOrderNumber)
                ?.toMapParams()
                ?.toMutableMap()
                ?: mutableMapOf()

            // Lấy danh sách dịch vụ
            val services = examinationReportRepository
                .findRegisterOrderServices(registerOrderNumber)
                .map { it.toMapParams(false) }

            // Fill report với dữ liệu
            val dataSource = JRBeanCollectionDataSource(services)
            val jasperPrint = JasperFillManager.fillReport(
                jasperReport,
                siteParams.apply {
                    this["LOGO"] = logo?.inputStream()
                } + registerOrderParams, // gộp 2 map
                dataSource
            )

            // Gộp vào mergedPrint
            if (mergedPrint == null) {
                mergedPrint = jasperPrint
            } else {
                mergedPrint!!.pages.addAll(jasperPrint.pages)
            }
        }

        // Nếu không có dữ liệu → trả về mảng rỗng
        if (mergedPrint == null) return ByteArray(0)

        // Xuất ra PDF dạng ByteArray (không ghi file)
        return JasperExportManager.exportReportToPdf(mergedPrint)
    }

    //Đơn thuốc
    fun examPrescriptionForExamination(examCode: String): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/exam-prescription.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.site()

        val prescriptionParams: MutableMap<String, Any?> =
            examinationReportRepository.findPrescriptionInfo(examCode)
                ?.toMapParams()
                ?.toMutableMap()
                ?: mutableMapOf()

        val detail = examinationReportRepository
            .findPrescriptionDetail(examCode)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + prescriptionParams), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

}