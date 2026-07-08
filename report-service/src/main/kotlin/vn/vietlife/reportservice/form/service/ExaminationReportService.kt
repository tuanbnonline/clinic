package vn.vietlife.reportservice.form.service

import net.sf.jasperreports.engine.*
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import net.sf.jasperreports.pdf.JRPdfExporter
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.outpatient.TreatmentPlan
import vn.vietlife.reportservice.constant.ReportType
import vn.vietlife.reportservice.form.payload.RegisterOrderPrintRequest
import vn.vietlife.reportservice.form.repository.ExaminationReportRepository
import vn.vietlife.reportservice.printcount.enums.PrintTable
import vn.vietlife.reportservice.printcount.service.PrintCountService
import vn.vietlife.reportservice.utils.CodeGenerator
import vn.vietlife.reportservice.utils.ReportUtils
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.abac.AbacGuard
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.mapper.toMapParams
import vn.vietlife.utils.mapper.withCamelCaseKeys
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class ExaminationReportService(
    private val categoryReportService: CategoryReportService,
    private val examinationReportRepository: ExaminationReportRepository,
    private val jpaUtils: JpaUtils,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,
    private val printCountService: PrintCountService,
    private val requestUtils: RequestUtils,
    private val abacGuard: AbacGuard
) {
    //Đơn thuốc
    fun examPrescription(prescriptionCode: String): ByteArray {
        val exams = examinationReportRepository.findPrimaryExamByPrescriptionCode(prescriptionCode, ExaminationDocType.PRIMARY.name)
        if (!exams.isEmpty()) {
            abacGuard.check(exams[0].withCamelCaseKeys(), Action.PRINT)
        }

        val siteParams = categoryReportService.headerParams()

        val prescriptionParams = examinationReportRepository
            .findExamPrescriptionInfo(prescriptionCode)
            .toMapParams()
            .toMutableMap()
        CodeGenerator.generateQrAndBarcode(prescriptionParams, barcodeReportUrl)

        val qrParams = categoryReportService.qr()

        val prescriptionDetail = examinationReportRepository.findExamPrescriptionDetail(prescriptionCode)

        val functionalFoods =
            prescriptionDetail.filter { it.pharmaClassCode == FixedCategoryCode.PHARMA_CLASS_FUNCTIONAL_FOOD_CODE.code }
                .map { it.toMapParams(false) }
        var functionalFoodJasperPrint: JasperPrint? = null
        if (functionalFoods.isNotEmpty()) {
            val functionalFoodJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-functional-foods-prescription.jrxml")
            val functionalFoodJasperReport = JasperCompileManager.compileReport(functionalFoodJasperTemplate)
            val functionalFoodDataSource = JRBeanCollectionDataSource(functionalFoods)
            functionalFoodJasperPrint = JasperFillManager.fillReport(
                functionalFoodJasperReport,
                (siteParams + prescriptionParams + getEmployee()),
                functionalFoodDataSource
            )
        }

        val narcoticDrugs =
            prescriptionDetail.filter { it.pharmaClassCode == FixedCategoryCode.PHARMA_CLASS_NARCOTIC_DRUG_CODE.code }
                .map { it.toMapParams(false) }
        var narcoticDrugJasperPrint: JasperPrint? = null
        if (narcoticDrugs.isNotEmpty()) {
            val narcoticDrugJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-narcotic-drugs-prescription.jrxml")
            val narcoticDrugJasperReport = JasperCompileManager.compileReport(narcoticDrugJasperTemplate)
            val narcoticDrugDataSource = JRBeanCollectionDataSource(narcoticDrugs)
            narcoticDrugJasperPrint =
                JasperFillManager.fillReport(
                    narcoticDrugJasperReport,
                    (siteParams + prescriptionParams + getEmployee()),
                    narcoticDrugDataSource
                )
        }

        val psychotropicDrugs =
            prescriptionDetail.filter { it.pharmaClassCode == FixedCategoryCode.PHARMA_CLASS_PSYCHOTROPIC_DRUG_CODE.code }
                .map { it.toMapParams(false) }
        var psychotropicDrugJasperPrint: JasperPrint? = null
        if (psychotropicDrugs.isNotEmpty()) {
            val psychotropicDrugJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-psychotropic-drug-prescription.jrxml")
            val psychotropicDrugJasperReport = JasperCompileManager.compileReport(psychotropicDrugJasperTemplate)
            val psychotropicDrugDataSource = JRBeanCollectionDataSource(psychotropicDrugs)
            psychotropicDrugJasperPrint =
                JasperFillManager.fillReport(
                    psychotropicDrugJasperReport,
                    (siteParams + prescriptionParams + getEmployee()),
                    psychotropicDrugDataSource
                )
        }

        val pharma =
            prescriptionDetail.filter { it.pharmaClassCode != FixedCategoryCode.PHARMA_CLASS_FUNCTIONAL_FOOD_CODE.code && it.pharmaClassCode != FixedCategoryCode.PHARMA_CLASS_NARCOTIC_DRUG_CODE.code && it.pharmaClassCode != FixedCategoryCode.PHARMA_CLASS_PSYCHOTROPIC_DRUG_CODE.code }
                .map { it.toMapParams(false) }
        var pharmaJasperPrint: JasperPrint? = null
        if (pharma.isNotEmpty()) {
            val pharmaJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-prescription.jrxml")
            val pharmaJasperReport = JasperCompileManager.compileReport(pharmaJasperTemplate)
            val pharmaDataSource = JRBeanCollectionDataSource(pharma)
            pharmaJasperPrint =
                JasperFillManager.fillReport(
                    pharmaJasperReport,
                    (siteParams + prescriptionParams + qrParams + getEmployee()),
                    pharmaDataSource
                )
        }

        val prints = listOfNotNull(
            pharmaJasperPrint,
            psychotropicDrugJasperPrint,
            narcoticDrugJasperPrint,
            functionalFoodJasperPrint
        ).filter { it.pages?.isNotEmpty() == true }
        val output = ByteArrayOutputStream()
        val exporter = JRPdfExporter()
        exporter.setExporterInput(SimpleExporterInput.getInstance(prints))
        exporter.setExporterOutput(SimpleOutputStreamExporterOutput(output))
        exporter.exportReport()

        return output.toByteArray()
    }

    //Gộp Đơn thuốc
    fun registerPrescription(registerCode: String): ByteArray {
        val exams = examinationReportRepository.findPrimaryExamByRegisterCode(registerCode, ExaminationDocType.PRIMARY.name)
        if (!exams.isEmpty()) {
            abacGuard.check(exams[0].withCamelCaseKeys(), Action.PRINT)
        }

        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/register-prescription.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()

        val prescriptionParams = examinationReportRepository
            .findRegisterInfo(registerCode)
            ?.toMapParams()
            ?.toMutableMap()
            ?: mutableMapOf()

        CodeGenerator.generateQrAndBarcode(prescriptionParams, barcodeReportUrl)

        val detail = examinationReportRepository
            .findRegisterPrescriptionDetail(registerCode)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)

        ReportUtils.checkReportDataNotEmpty(ReportType.EXAM_PRESCRIPTION_SUMMARY, detail)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + prescriptionParams + getEmployee()), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Kết quả khám
    fun specialistExaminationResult(examNumber: String): ByteArray {
        val jasperTemplate =
            this::class.java.getResourceAsStream("/jasper-templates/specialist-examination-result.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()

        val specialistExaminationResult = examinationReportRepository.findSpecialistExaminationResult(examNumber)
        val examinationResultParams = specialistExaminationResult.toMapParams()
            .toMutableMap()
        examinationResultParams["TREATMENT_PLAN"] =
            specialistExaminationResult.treatmentPlan?.let {
                TreatmentPlan.getLabel(it).toString()
            } ?: ""

        examinationResultParams["PRINT_COUNT"] = getPrintCount(
            PrintTable.SPECIALIST_EXAMINATION_RESULT.tableName,
            "hms",
            "exam",
            examinationResultParams["EXAM_ID"]
        )

        CodeGenerator.generateQrAndBarcode(examinationResultParams, barcodeReportUrl)

        val jasperPrint =
            JasperFillManager.fillReport(jasperReport, (siteParams + examinationResultParams + getEmployee()), JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Kết quả khám tổng hợp
    fun examinationResult(examNumber: String): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/examination-result.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()

        val examinationResult = examinationReportRepository.findExaminationResult(examNumber)
        val examinationResultParams = examinationResult
            .toMapParams()
            .toMutableMap()
        examinationResultParams["TREATMENT_PLAN"] =
            examinationResult.treatmentPlan?.let {
                TreatmentPlan.getLabel(it).toString()
            } ?: ""

        CodeGenerator.generateQrAndBarcode(examinationResultParams, barcodeReportUrl)

        val services = mapOf(
            "SERVICES" to examinationReportRepository.findExamServices(examNumber)
        )
        val prescriptionDetail = mapOf(
            "PRESCRIPTION_DETAIL" to examinationReportRepository.findExamPrescriptionDetailByExam(examNumber),
        )

        ReportUtils.checkReportDataNotEmpty(ReportType.EXAMINATION_RESULT, services["SERVICES"], prescriptionDetail["PRESCRIPTION_DETAIL"])

        val jasperPrint =
            JasperFillManager.fillReport(
                jasperReport,
                (siteParams + examinationResultParams + services + prescriptionDetail + getEmployee()),
                JREmptyDataSource()
            )
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Phiếu chỉ định dịch vụ
    fun registerOrder(registerOrderNumber: String, hasPrice: Boolean): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/register-order.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()

        val registerOrderParams = examinationReportRepository
            .findRegisterOrderInfo(registerOrderNumber)
            ?.toMapParams()
            ?.toMutableMap()
            ?: mutableMapOf()

        registerOrderParams["SHOW_PRICE"] = hasPrice

        CodeGenerator.generateQrAndBarcode(registerOrderParams, barcodeReportUrl)

        val services = examinationReportRepository
            .findRegisterOrderServices(registerOrderNumber)
            .map { it.toMapParams(false) }

        ReportUtils.checkReportDataNotEmpty(ReportType.REGISTER_ORDERS, services)

        val dataSource = JRBeanCollectionDataSource(services)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + registerOrderParams + getEmployee()), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Đơn thuốc kê tay
    fun examPrescriptionManual(examId: UUID): ByteArray {
        val exams = examinationReportRepository.findPrimaryExamById(examId, ExaminationDocType.PRIMARY.name)
        if (!exams.isEmpty()) {
            abacGuard.check(exams[0].withCamelCaseKeys(), Action.PRINT)
        }

        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/exam-prescription-manual.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()

        val prescriptionParams = examinationReportRepository
            .findRegisterPrescriptionManual(examId)
            ?.toMapParams()
            ?.toMutableMap()
            ?: mutableMapOf()

        CodeGenerator.generateQrAndBarcode(prescriptionParams, barcodeReportUrl)

        val detail = examinationReportRepository
            .findExamPrescriptionManualDetail(examId)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)

        ReportUtils.checkReportDataNotEmpty(ReportType.EXAM_PRESCRIPTION_MANUAL, detail)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + prescriptionParams + getEmployee()), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun registerOrders(request: RegisterOrderPrintRequest): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/register-order.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)
        val siteParams = categoryReportService.headerParams()
        var mergedPrint: JasperPrint? = null

        request.registerOrderNumbers.forEachIndexed { _, registerOrderNumber ->

            // Lấy thông tin phiếu đăng ký khám
            val registerOrderParams = examinationReportRepository
                .findRegisterOrderInfo(registerOrderNumber)
                ?.toMapParams()
                ?.toMutableMap()
                ?: mutableMapOf()

            registerOrderParams["SHOW_PRICE"] = false

            CodeGenerator.generateQrAndBarcode(registerOrderParams, barcodeReportUrl)

            resolveDiagnosis(registerOrderParams)

            // Lấy danh sách dịch vụ
            val services = examinationReportRepository
                .findRegisterOrderServices(registerOrderNumber)
                .map { it.toMapParams(false) }

            // Fill report với dữ liệu
            val dataSource = JRBeanCollectionDataSource(services)
            val jasperPrint = JasperFillManager.fillReport(
                jasperReport,
                siteParams.apply {
                } + registerOrderParams + getEmployee(), // gộp 2 map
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
        val exams = examinationReportRepository.findPrimaryExamByCode(examCode, ExaminationDocType.PRIMARY.name)
        if (!exams.isEmpty()) {
            abacGuard.check(exams[0].withCamelCaseKeys(), Action.PRINT)
        }

        val siteParams = categoryReportService.headerParams()

        val prescriptionParams: MutableMap<String, Any?> =
            examinationReportRepository.findPrescriptionInfo(examCode)
                ?.toMapParams()
                ?.toMutableMap()
                ?: mutableMapOf()
        CodeGenerator.generateQrAndBarcode(prescriptionParams, barcodeReportUrl, "PRESCRIPTION_CODE")

        val qrParams = categoryReportService.qr()

        val prescriptionDetail = examinationReportRepository.findPrescriptionDetail(examCode)

        val functionalFoods =
            prescriptionDetail.filter { it.pharmaClassCode == FixedCategoryCode.PHARMA_CLASS_FUNCTIONAL_FOOD_CODE.code }
                .map { it.toMapParams(false) }
        var functionalFoodJasperPrint: JasperPrint? = null
        if (functionalFoods.isNotEmpty()) {
            val functionalFoodJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-functional-foods-prescription.jrxml")
            val functionalFoodJasperReport = JasperCompileManager.compileReport(functionalFoodJasperTemplate)
            val functionalFoodDataSource = JRBeanCollectionDataSource(functionalFoods)
            functionalFoodJasperPrint = JasperFillManager.fillReport(
                functionalFoodJasperReport,
                (siteParams + prescriptionParams + getEmployee()),
                functionalFoodDataSource
            )
        }

        val narcoticDrugs =
            prescriptionDetail.filter { it.pharmaClassCode == FixedCategoryCode.PHARMA_CLASS_NARCOTIC_DRUG_CODE.code }
                .map { it.toMapParams(false) }
        var narcoticDrugJasperPrint: JasperPrint? = null
        if (narcoticDrugs.isNotEmpty()) {
            val narcoticDrugJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-narcotic-drugs-prescription.jrxml")
            val narcoticDrugJasperReport = JasperCompileManager.compileReport(narcoticDrugJasperTemplate)
            val narcoticDrugDataSource = JRBeanCollectionDataSource(narcoticDrugs)
            narcoticDrugJasperPrint =
                JasperFillManager.fillReport(
                    narcoticDrugJasperReport,
                    (siteParams + prescriptionParams + getEmployee()),
                    narcoticDrugDataSource
                )
        }

        val psychotropicDrugs =
            prescriptionDetail.filter { it.pharmaClassCode == FixedCategoryCode.PHARMA_CLASS_PSYCHOTROPIC_DRUG_CODE.code }
                .map { it.toMapParams(false) }
        var psychotropicDrugJasperPrint: JasperPrint? = null
        if (psychotropicDrugs.isNotEmpty()) {
            val psychotropicDrugJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-psychotropic-drug-prescription.jrxml")
            val psychotropicDrugJasperReport = JasperCompileManager.compileReport(psychotropicDrugJasperTemplate)
            val psychotropicDrugDataSource = JRBeanCollectionDataSource(psychotropicDrugs)
            psychotropicDrugJasperPrint =
                JasperFillManager.fillReport(
                    psychotropicDrugJasperReport,
                    (siteParams + prescriptionParams + getEmployee()),
                    psychotropicDrugDataSource
                )
        }

        val pharma =
            prescriptionDetail.filter { it.pharmaClassCode != FixedCategoryCode.PHARMA_CLASS_FUNCTIONAL_FOOD_CODE.code && it.pharmaClassCode != FixedCategoryCode.PHARMA_CLASS_NARCOTIC_DRUG_CODE.code && it.pharmaClassCode != FixedCategoryCode.PHARMA_CLASS_PSYCHOTROPIC_DRUG_CODE.code }
                .map { it.toMapParams(false) }
        var pharmaJasperPrint: JasperPrint? = null
        if (pharma.isNotEmpty()) {
            val pharmaJasperTemplate =
                this::class.java.getResourceAsStream("/jasper-templates/exam-prescription.jrxml")
            val pharmaJasperReport = JasperCompileManager.compileReport(pharmaJasperTemplate)
            val pharmaDataSource = JRBeanCollectionDataSource(pharma)
            pharmaJasperPrint =
                JasperFillManager.fillReport(
                    pharmaJasperReport,
                    (siteParams + prescriptionParams + qrParams + getEmployee()),
                    pharmaDataSource
                )
        }

        val prints = listOfNotNull(
            pharmaJasperPrint,
            psychotropicDrugJasperPrint,
            narcoticDrugJasperPrint,
            functionalFoodJasperPrint
        ).filter { it.pages?.isNotEmpty() == true }

        ReportUtils.checkReportDataNotEmpty(ReportType.EXAM_PRESCRIPTION, prints, prints, prints)

        val output = ByteArrayOutputStream()
        val exporter = JRPdfExporter()
        exporter.setExporterInput(SimpleExporterInput.getInstance(prints))
        exporter.setExporterOutput(SimpleOutputStreamExporterOutput(output))
        exporter.exportReport()

        return output.toByteArray()
    }

    fun registerOrderSummary(registerOrderNumberList: RegisterOrderPrintRequest): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/register-order-summary.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()

        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
        val registerOrderParams = examinationReportRepository
            .findRegisterOrderSummary(registerOrderNumberList)
            .firstOrNull()
            ?.let { projection ->
                projection.javaClass.methods
                    .filter {
                        it.name.startsWith("get") &&
                                it.parameterCount == 0 &&
                                it.declaringClass != Any::class.java
                    }
                    .associate { method ->
                        val key = method.name
                            .removePrefix("get")
                            .replace(Regex("([a-z])([A-Z])"), "$1_$2")
                            .uppercase()
                        val rawValue = try {
                            method.invoke(projection)
                        } catch (e: Exception) {
                            null
                        }
                        val value = when (rawValue) {
                            is LocalDateTime -> rawValue.format(formatter)
                            else -> rawValue
                        }
                        key to value
                    }
                    .toMutableMap()
            } ?: mutableMapOf()

        CodeGenerator.generateQrAndBarcode(registerOrderParams, barcodeReportUrl)

        resolveDiagnosis(registerOrderParams)

        val services = examinationReportRepository
            .findRegisterOrderServicesSummary(registerOrderNumberList)
            .map { it.toMapParams(false) }

        ReportUtils.checkReportDataNotEmpty(ReportType.REGISTER_ORDERS_SUMMARY, services)

        val dataSource = JRBeanCollectionDataSource(services)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, (siteParams + getEmployee() + registerOrderParams), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportRegisterOrderFollowUpAppointment(examId: UUID): ByteArray {
        val jasperTemplate =
            this::class.java.getResourceAsStream("/jasper-templates/register-order-follow-up-appointment.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()
        val qrParams = categoryReportService.qr()
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        siteParams["SITE_CODE"] = generateCode(siteParams["SITE_CODE"])

        val prescriptionParams = examinationReportRepository
            .exportRegisterOrderFollowUpAppointment(examId)
            .takeIf { it.isNotEmpty() }
            ?.let { results ->
                val first = results.first()
                val baseMap = linkedMapOf<String, Any?>(
                    "PATIENT_FULL_NAME" to (first.patientFullName ?: ""),
                    "PATIENT_GENDER" to (first.patientGender ?: ""),
                    "PATIENT_ADDRESS" to (first.patientAddress ?: ""),
                    "DIAGNOSIS" to (first.diagnosis ?: ""),
                    "EXAM_DATE" to (first.examDate?.let { formatter.format(it) } ?: ""),
                    "PATIENT_DATE_OF_BIRTH" to (first.patientDateOfBirth?.let { formatter.format(it) } ?: ""),
                    "APPOINTMENT_DATE" to (first.appointmentDate?.let { formatter.format(it) } ?: "")
                )
                val associatedDiseases = results
                    .mapNotNull { r ->
                        if (!r.icdCode.isNullOrBlank() && !r.icdContent.isNullOrBlank())
                            "${r.icdCode} - ${r.icdContent}"
                        else ""
                    }
                    .joinToString("; ")
                baseMap["ASSOCIATED_DISEASES"] = associatedDiseases
                baseMap
            } ?: mutableMapOf()

        CodeGenerator.generateQrAndBarcode(prescriptionParams, barcodeReportUrl)

        val dataSource = JRBeanCollectionDataSource(mutableListOf<String>())

        val jasperPrint =
            JasperFillManager.fillReport(jasperReport, (siteParams + qrParams + prescriptionParams + getEmployee()), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Giấy giới thiệu vào viện
    fun referralHospitalization(examNumber: String): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/referral_hospitalization.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val siteParams = categoryReportService.headerParams()

        val referralHospitalizationParams = examinationReportRepository
            .findReferralHospitalization(examNumber)
            .toMapParams()
            .toMutableMap()

        CodeGenerator.generateQrAndBarcode(referralHospitalizationParams, barcodeReportUrl)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            (siteParams + referralHospitalizationParams + getEmployee()),
            JREmptyDataSource()
        )
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    //Lịch sử khám bệnh nhân theo registerCode
    fun specialistExaminationResultByRegisterId(registerId: UUID): ByteArray {

        val jasperTemplate =
            this::class.java.getResourceAsStream("/jasper-templates/specialist-examination-result.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)
        val siteParams = categoryReportService.headerParams()
        var mergedPrint: JasperPrint? = null

        val examNumbers = examinationReportRepository.findExamNumberByRegisterId(registerId)
        examNumbers.forEachIndexed { _, examNumber ->
            val specialistExaminationResult = examinationReportRepository.findSpecialistExaminationResult(examNumber)
            val examinationResultParams = specialistExaminationResult.toMapParams()
                .toMutableMap()
            examinationResultParams["TREATMENT_PLAN"] =
                specialistExaminationResult.treatmentPlan?.let {
                    TreatmentPlan.getLabel(it).toString()
                } ?: ""

            CodeGenerator.generateQrAndBarcode(examinationResultParams, barcodeReportUrl)

            val jasperPrint =
                JasperFillManager.fillReport(jasperReport, (siteParams.run {
                    HashMap(this)
                } + examinationResultParams), JREmptyDataSource())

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

    private fun resolveDiagnosis(params: MutableMap<String, Any?>) {
        val isPrimary = (params["EXAM_DOC_TYPE"] as? ExaminationDocType) == ExaminationDocType.PRIMARY
        params["DIAGNOSIS"] = if (isPrimary) params["PRELIMINARY_DIAGNOSIS"] else ""
    }

    private fun generateCode(siteCode: Any?): String {
        val siteCodeString = siteCode ?: ""
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = "${jpaUtils.getCurrentSeqByTableName("register_order_follow_up_appointment")}".padStart(4, '0')
        return "${siteCodeString}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("register_order_follow_up_appointment")
        }
    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }

    private fun getPrintCount(
        printTableName: String,
        schemaName: String,
        tableName: String,
        tableId: Any?
    ): Int {
        return printCountService.increasePrintCount(
            printTableName,
            schemaName,
            tableName,
            tableId,
            requestUtils.getUserId()
        )
    }


}