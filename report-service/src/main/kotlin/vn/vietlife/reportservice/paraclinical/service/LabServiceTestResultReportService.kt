package vn.vietlife.reportservice.paraclinical.service

import org.springframework.transaction.annotation.Transactional
import net.sf.jasperreports.engine.*
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.core.constant.paraclinical.DoiTuongXNSoiTrucTiep
import vn.vietlife.core.constant.paraclinical.DoiTuongXNViSinhVat
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.LabResultHeaderProjection
import vn.vietlife.reportservice.paraclinical.repository.LabJdbcClient
import vn.vietlife.reportservice.utils.CodeGenerator
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.mapper.toMapParams
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class LabTestResultReportService(
    val labJdbcClient: LabJdbcClient,
    val modelMapper: ModelMapper,
    val requestUtils: RequestUtils,
    val categoryReportService: CategoryReportService,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,
) {
    companion object {
        const val JRXML_DIRECTORY_PATH = "/jasper-templates/service-result/lab"
    }

//    fun buildResultHeader(resultHeaderId: UUID): LabResultHeaderProjection {
//        return labJdbcClient.findPrintResultHeaderByResultHeaderId(
//            resultHeaderId,
//            ClsServiceResultHeaderStatus.COMPLETE.name,
//            ServiceType.XN.name
//        ).orElseThrow {
//            NotFoundException("resultHeaderFound", "Không tìm thấy phiếu kết quả $resultHeaderId")
//        }
//    }

    fun buildResultHeader(resultHeaderId: UUID, resultHeaderStatus: ClsServiceResultHeaderStatus): LabResultHeaderProjection {
        return labJdbcClient.findPrintResultHeaderByResultHeaderId(
            resultHeaderId,
//            resultHeaderStatus.name,
            ServiceType.XN.name
        ).orElseThrow {
            NotFoundException("resultHeaderFound", "Không tìm thấy phiếu kết quả $resultHeaderId")
        }
    }

    fun buildPageHeaderAndPageFooter(
        resultHeaderPrint: LabResultHeaderProjection
    ): MutableMap<String, Any?> {
        val resultHeaderParams = resultHeaderPrint.toMapParams(truncateToMinute = true).toMutableMap()
        resultHeaderParams["LOGO"] = categoryReportService.getLogo()
        CodeGenerator.generateQrAndBarcode(resultHeaderParams, barcodeReportUrl)
        resultHeaderParams.putAll(getEmployee())
        resultHeaderParams.putAll(categoryReportService.headerParams())

//        val format = DateTimeFormatter.ofPattern("HH'h'mm 'ngày' dd 'tháng' MM 'năm' yyyy")
        val format = DateTimeFormatter.ofPattern("'Ngày' dd 'tháng' MM 'năm' yyyy")
        resultHeaderParams["SIGNED_AT_SUMMARY"] = resultHeaderPrint.signedAt?.format(format)
        resultHeaderParams["REPORTED_AT_SUMMARY"] = resultHeaderPrint.reportedAt?.format(format)

        resultHeaderParams["PRINTER_NAME"] = labJdbcClient.findFullNameByEmployeeId(requestUtils.getEmployeeId()!!)
        val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
        resultHeaderParams["PRINTED_AT"] = LocalDateTime.now().format(dateTimeFormatter)
        return resultHeaderParams
    }

    fun buildPdfFileName(resultHeaderPrint: LabResultHeaderProjection, identification: String): String {
        val fileName = resultHeaderPrint.patientFullNameUnaccent?.replace(" ", "-")
        return "${fileName}-${resultHeaderPrint.patientDateOfBirth?.year}-${identification}.pdf"
    }

    fun buildTestResultByResultHeaderId(
        resultHeaderId: UUID,
        resultHeaderStatus: ClsServiceResultHeaderStatus,
        throwException: Boolean = true
    ): Pair<JasperPrint?, LabResultHeaderProjection> {
        val resultHeaderPrint = buildResultHeader(resultHeaderId, resultHeaderStatus)
        val resultHeaderParams = buildPageHeaderAndPageFooter(resultHeaderPrint)

        val serviceGroupCode = ServiceGroupCode.valueOf(resultHeaderPrint.serviceGroupCode!!)
        val routineServiceGroups = listOf(
            ServiceGroupCode.XNHH,
            ServiceGroupCode.XNNT,
            ServiceGroupCode.XNSH,
            ServiceGroupCode.XNMD,
            ServiceGroupCode.XNDN
        )
        val jasperPrint = when (serviceGroupCode) {
            in routineServiceGroups -> getRoutineTestResult(
                resultHeaderId,
                resultHeaderParams,
                serviceGroupCode,
                listOf(),
                resultHeaderStatus
            )

            ServiceGroupCode.XNTBH -> getCytologyTestResult(resultHeaderId, resultHeaderParams)
            ServiceGroupCode.XNGPB -> getPathologyTestResult(resultHeaderId, resultHeaderParams)
            ServiceGroupCode.XNVS -> getMicrobiologyTestResult(resultHeaderId, resultHeaderParams)
            else -> if (throwException) throw OperationException(
                "serviceGroupCode.notSupport",
                "Dịch vụ không hổ trợ phiếu kết quả."
            ) else null
        }
        return jasperPrint to resultHeaderPrint
    }

//    fun exportPdfTestResultByResultHeaderId(resultHeaderId: UUID): ResponseEntity<ByteArray> {
//        val (jasperPrint, resultHeaderPrint) = buildTestResultByResultHeaderId(resultHeaderId)
//
//        val fileName = buildPdfFileName(resultHeaderPrint, resultHeaderPrint.sid!!)
//        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
//    }

    fun exportPdfTestResultByResultHeaderId(resultHeaderId: UUID, resultHeaderStatus: ClsServiceResultHeaderStatus): ResponseEntity<ByteArray> {
        val (jasperPrint, resultHeaderPrint) = buildTestResultByResultHeaderId(resultHeaderId, resultHeaderStatus)

        val fileName = buildPdfFileName(resultHeaderPrint, resultHeaderPrint.sid!!)
        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
    }

//    fun exportPdfTestResultByRegisterId(registerId: UUID): ResponseEntity<ByteArray> {
//        val resultHeaderIds = labJdbcClient.getAllResultHeaderByRegisterId(
//            registerId,
//            ClsServiceResultHeaderStatus.COMPLETE.name,
//            ServiceType.XN.name
//        )
//        return exportPdfTestResultByResultHeaderIds(resultHeaderIds)
//    }

    fun exportPdfTestResultByRegisterId(registerId: UUID, resultHeaderStatus: ClsServiceResultHeaderStatus): ResponseEntity<ByteArray> {
        val resultHeaderIds = labJdbcClient.getAllResultHeaderByRegisterId(
            registerId,
            resultHeaderStatus.name,
            ServiceType.XN.name
        )
        return exportPdfTestResultByResultHeaderIds(resultHeaderIds, resultHeaderStatus)
    }

    fun exportPdfTestResultByResultHeaderIds(resultHeaderIds: List<UUID>, resultHeaderStatus: ClsServiceResultHeaderStatus): ResponseEntity<ByteArray> {
        var mergedPrint: JasperPrint? = null

        for (resultHeaderId in resultHeaderIds) {
            val (print, result) =
                buildTestResultByResultHeaderId(resultHeaderId, resultHeaderStatus,false)
            if (result.isOutService == true || print == null) continue

            mergedPrint =
                mergedPrint?.apply {
                    pages.addAll(print.pages)
                } ?: print
        }


        if (mergedPrint == null) {
            return ByteArray(0).toPdfResponse("ketquaxetnghiem.pdf")
        }

        return JasperExportManager
            .exportReportToPdf(mergedPrint)
            .toPdfResponse("ketquaxetnghiem.pdf")
    }


    //THUONG QUY: HUYET HOC, NUOC TIEU, SINH HOA, MIEN DICH, DI NGUYEN
//    fun getRoutineTestResult(
//        resultHeaderId: UUID,
//        resultHeaderParams: MutableMap<String, Any?>,
//        serviceGroupCode: ServiceGroupCode,
//        testIds: List<UUID>
//    ): JasperPrint {
//        val serviceGroupCodes = listOf(
//            ServiceGroupCode.XNHH,
//            ServiceGroupCode.XNNT,
//            ServiceGroupCode.XNSH,
//            ServiceGroupCode.XNMD,
//        )
//        val jrxmlFileName = when (serviceGroupCode) {
//            ServiceGroupCode.XNDN -> "phieu_kq_xn_dn.jrxml"
//            in serviceGroupCodes -> "phieu_kq_xn_routine.jrxml"
//            else -> throw OperationException("serviceGroupCode.notSupport", "Dịch vụ không hổ trợ phiếu kết quả.")
//        }
//
//        val jasperReport = getJasperReport(jrxmlFileName)
//
//        val detail = labJdbcClient.findAllRoutineServiceTestResultAllByResultHeaderId(
//            resultHeaderId,
//            testIds
////            ClsServiceResultHeaderStatus.COMPLETE.name,
////            ServiceResultTestStatus.CONFIRM.name
//        )
//            .map {
//                it.testParameter = it.testParameter ?: false
//                it.toMapParams(false) }
//        val dataSource = JRBeanCollectionDataSource(detail)
//        resultHeaderParams["ROUTINE_DETAIL"] = dataSource
//        return JasperFillManager.fillReport(jasperReport, resultHeaderParams, JREmptyDataSource())
//    }

    //THUONG QUY: HUYET HOC, NUOC TIEU, SINH HOA, MIEN DICH, DI NGUYEN
    fun getRoutineTestResult(
        resultHeaderId: UUID,
        resultHeaderParams: MutableMap<String, Any?>,
        serviceGroupCode: ServiceGroupCode,
        testIds: List<UUID>,
        resultHeaderStatus: ClsServiceResultHeaderStatus
    ): JasperPrint {
        val serviceGroupCodes = listOf(
            ServiceGroupCode.XNHH,
            ServiceGroupCode.XNNT,
            ServiceGroupCode.XNSH,
            ServiceGroupCode.XNMD,
        )
        val jrxmlFileName = when (serviceGroupCode) {
            ServiceGroupCode.XNDN -> "phieu_kq_xn_dn.jrxml"
            in serviceGroupCodes -> "phieu_kq_xn_routine.jrxml"
            else -> throw OperationException("serviceGroupCode.notSupport", "Dịch vụ không hổ trợ phiếu kết quả.")
        }

        val jasperReport = getJasperReport(jrxmlFileName)

        val detail = labJdbcClient.findAllRoutineServiceTestResultAllByResultHeaderId(
            resultHeaderId,
            testIds,
//            resultHeaderStatus.name,
            ServiceResultTestStatus.CONFIRM.name
        )
            .map {
                it.testParameter = it.testParameter ?: false
                it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)
        resultHeaderParams["ROUTINE_DETAIL"] = dataSource
        return JasperFillManager.fillReport(jasperReport, resultHeaderParams, JREmptyDataSource())
    }

    //TE BAO HOC
    fun getCytologyTestResult(resultHeaderId: UUID, resultHeaderParams: MutableMap<String, Any?>): JasperPrint {
        resultHeaderParams.putAll(
            labJdbcClient.findAllTBHServiceTestResultAllByResultHeaderId(resultHeaderId)
        )
        val jasperReport = getJasperReport("phieu_kq_xn_tbh.jrxml")
        return JasperFillManager.fillReport(jasperReport, resultHeaderParams, JREmptyDataSource())
    }

    //GIAI PHAU BENH
    fun getPathologyTestResult(resultHeaderId: UUID, resultHeaderParams: MutableMap<String, Any?>): JasperPrint {
        resultHeaderParams.putAll(
            labJdbcClient.findAllGPBServiceTestResultAllByResultHeaderId(resultHeaderId)
        )
        val jasperReport = getJasperReport("phieu_kq_xn_gpb.jrxml")
        return JasperFillManager.fillReport(jasperReport, resultHeaderParams, JREmptyDataSource())
    }

    //-----------------------------------VI SINH---------------------------------//
    //VI SINH SOI TUOI
    fun getMicrobiologyTestResult(resultHeaderId: UUID, resultHeaderParams: MutableMap<String, Any?>): JasperPrint {
        val microscopyStain = labJdbcClient.findMicroscopyStainServiceTestResultAllByResultHeaderId(resultHeaderId)

        val microTestMethods = labJdbcClient.findAllMicroTestMethodByMicroscopyStainId(microscopyStain["id"]!! as UUID)
        microTestMethods.forEach {
            it["objectName"] = DoiTuongXNSoiTrucTiep.valueOf(it["objectId"]!! as String).label
        }
        resultHeaderParams["SOI_TUOI_MAP"] = microscopyStain
        resultHeaderParams["SOI_TUOI_DETAIL"] = JRBeanCollectionDataSource(microTestMethods)

        val microBiochemical = labJdbcClient.findMicroBiochemicalServiceTestResultAllByResultHeaderId(resultHeaderId)
        val microBiochemicalDetails =
            labJdbcClient.findAllMicroBiochemicalDetailByMicroBiochemicalId(microBiochemical["id"]!! as UUID)
        microBiochemicalDetails.forEach {
            it["objectName"] = DoiTuongXNViSinhVat.valueOf(it["objectId"]!! as String).label
        }

        resultHeaderParams["TINH_CHAT_VS_MAP"] = microBiochemical
        resultHeaderParams["TINH_CHAT_VS_DETAIL"] = JRBeanCollectionDataSource(microBiochemicalDetails)

        val microObservations =
            labJdbcClient.findAllMicroObservationServiceTestResultAllByResultHeaderId(resultHeaderId)
        resultHeaderParams["VS_VAT_DETAIL"] = JRBeanCollectionDataSource(microObservations)

        val antibiograms = labJdbcClient.findAllAntibiogramServiceTestResultAllByResultHeaderId(resultHeaderId)
        resultHeaderParams["KHANG_SINH_DO_DETAIL"] = JRBeanCollectionDataSource(antibiograms)
        val jasperReport = getJasperReport("phieu_kq_xn_vs.jrxml")
        return JasperFillManager.fillReport(jasperReport, resultHeaderParams, JREmptyDataSource())
    }


    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }

    private val reportCache = mutableMapOf<String, JasperReport>()

    private fun getJasperReport(fileName: String): JasperReport {
        return reportCache.getOrPut(fileName) {
            val stream = javaClass.getResourceAsStream("$JRXML_DIRECTORY_PATH/$fileName")
                ?: throw IllegalStateException("Không tìm thấy file JRXML: $fileName")
            JasperCompileManager.compileReport(stream)
        }
    }


//    fun exportPdfRoutineTestResultRegisterId(registerId: UUID): ResponseEntity<ByteArray> {
//        val resultHeaderPrint = labJdbcClient.findPrintResultHeaderByRegisterId(
//            registerId, ServiceType.XN.name,
//            ClsServiceResultHeaderStatus.COMPLETE.name
//        ).first()
//        val registerParams = buildPageHeaderAndPageFooter(resultHeaderPrint)
//
//        val serviceGroupCodes = listOf(
//            ServiceGroupCode.XNHH.name,
//            ServiceGroupCode.XNNT.name,
//            ServiceGroupCode.XNSH.name,
//            ServiceGroupCode.XNMD.name,
//        )
//
//        val jasperReport = getJasperReport("phieu_kq_xn_ho_so_routine.jrxml")
//
//        val detail = labJdbcClient.findAllRoutineServiceTestResultAllByRegisterId(
//            registerId,
//            ClsServiceResultHeaderStatus.COMPLETE.name,
//            ServiceResultTestStatus.CONFIRM.name,
//            serviceGroupCodes
//        )
//            .map { it.toMapParams(false) }
//        val dataSource = JRBeanCollectionDataSource(detail)
//        registerParams["ROUTINE_DETAIL"] = dataSource
//
//        val jasperPrint = JasperFillManager.fillReport(jasperReport, registerParams, JREmptyDataSource())
//
//        val fileName = buildPdfFileName(resultHeaderPrint, resultHeaderPrint.registerCode!!)
//        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
//    }

    fun exportPdfRoutineTestResultRegisterId(registerId: UUID, resultHeaderStatus: ClsServiceResultHeaderStatus): ResponseEntity<ByteArray> {
        val resultHeaderPrint = labJdbcClient.findPrintResultHeaderByRegisterId(
            registerId, ServiceType.XN.name, resultHeaderStatus.name
        ).first()
        val registerParams = buildPageHeaderAndPageFooter(resultHeaderPrint)

        val serviceGroupCodes = listOf(
            ServiceGroupCode.XNHH.name,
            ServiceGroupCode.XNNT.name,
            ServiceGroupCode.XNSH.name,
            ServiceGroupCode.XNMD.name,
        )

        val jasperReport = getJasperReport("phieu_kq_xn_ho_so_routine.jrxml")

        val detail = labJdbcClient.findAllRoutineServiceTestResultAllByRegisterId(
            registerId,resultHeaderStatus.name,
            serviceGroupCodes
        )
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(detail)
        registerParams["ROUTINE_DETAIL"] = dataSource

        val jasperPrint = JasperFillManager.fillReport(jasperReport, registerParams, JREmptyDataSource())

        val fileName = buildPdfFileName(resultHeaderPrint, resultHeaderPrint.registerCode!!)
        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
    }


//    fun exportPdfRoutineTestResultInTestId(resultHeaderId: UUID, testIds: List<UUID>): Any? {
//        val resultHeaderPrint = buildResultHeader(resultHeaderId)
//        val resultHeaderParams = buildPageHeaderAndPageFooter(resultHeaderPrint)
//        val jasperPrint = getRoutineTestResult(
//            resultHeaderId, resultHeaderParams,
//            ServiceGroupCode.valueOf(resultHeaderPrint.serviceGroupCode!!),
//            testIds
//        )
//        val fileName = buildPdfFileName(resultHeaderPrint, resultHeaderPrint.sid!!)
//        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
//    }

    fun exportPdfRoutineTestResultInTestId(resultHeaderId: UUID, testIds: List<UUID>, resultHeaderStatus: ClsServiceResultHeaderStatus): Any? {
        val resultHeaderPrint = buildResultHeader(resultHeaderId, resultHeaderStatus)
        val resultHeaderParams = buildPageHeaderAndPageFooter(resultHeaderPrint)
        val jasperPrint = getRoutineTestResult(
            resultHeaderId, resultHeaderParams,
            ServiceGroupCode.valueOf(resultHeaderPrint.serviceGroupCode!!),
            testIds,
            resultHeaderStatus
        )
        val fileName = buildPdfFileName(resultHeaderPrint, resultHeaderPrint.sid!!)
        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
    }


}