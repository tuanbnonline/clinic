package vn.vietlife.lisservice.business.service

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.lisservice.business.event.LisTestResult2HisEvent
import vn.vietlife.lisservice.business.event.TestResult2HisDTO
import vn.vietlife.lisservice.business.lab_analyzer.LabTestInquiry
import vn.vietlife.lisservice.business.lab_analyzer.LabTestResult
import vn.vietlife.lisservice.business.repository.HisJDBCTemplate
import vn.vietlife.lisservice.business.repository.TestResultRepository
import vn.vietlife.lisservice.business.entity.TestResult
import vn.vietlife.lisservice.business.lab_analyzer.adviacentaur.AdviaCentaurCP
import vn.vietlife.lisservice.business.lab_analyzer.celldyn3200.CellDyn3200
import vn.vietlife.lisservice.business.lab_analyzer.clinitek_status.ClinitekStatus
import vn.vietlife.lisservice.business.lab_analyzer.cobasc311.CobasC311
import vn.vietlife.lisservice.business.lab_analyzer.cobase411.CobasE411
import vn.vietlife.lisservice.business.lab_analyzer.dxh500.DxH500
import vn.vietlife.lisservice.business.lab_analyzer.sensacore.SensacoreParser
import vn.vietlife.lisservice.business.repository.*
import vn.vietlife.lisservice.business.repository.SpecimenRepository
import vn.vietlife.lisservice.business.repository.SpecimenTestRepository
import vn.vietlife.lisservice.business.dto.PatientTestResultRequest
import vn.vietlife.lisservice.business.repository.ServiceAnalyzerRefRangeRepository
import vn.vietlife.lisservice.business.dto.ServiceParameterTestResultRequest
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.AdminClient
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class TestResultService(
    val eventPublisher: ApplicationEventPublisher,
    private val serviceAnalyzerRefRangeRepository: ServiceAnalyzerRefRangeRepository,
    private val specimenRepository: SpecimenRepository,
    private val specimenTestRepository: SpecimenTestRepository,
    val serviceAnalyzerRefRangeService: ServiceAnalyzerRefRangeService,
    private val testResultRepository: TestResultRepository,
    private val hisJDBCTemplate: HisJDBCTemplate,
    private val adminClient: AdminClient,
    private val modelMapper: ModelMapper
) {
    val au400 = AU400(
        this::processTestResult,
        this::processInquiry
    )

    val cellDyn3200 = CellDyn3200(this::processTestResult)
    val clinitekStatus = ClinitekStatus(this::processTestResult)
    val adviaCentaurCP = AdviaCentaurCP(this::processTestResult, this::processInquiry)
    val sensacoreParser = SensacoreParser(this::processTestResult)
    val cobasC311 = CobasC311(this::processTestResult, this::processInquiry)
    val cobasE411 = CobasE411(this::processTestResult, this::processInquiry)
    val dxh500 = DxH500(this::processTestResult, this::processInquiry)


    fun processComport(labAnalyzerId: UUID, rawText: String): String? {
        val labAnalyzer = hisJDBCTemplate.findMachineDTOByMachineId(labAnalyzerId)
            .orElseThrow {
                NotFoundException(
                    "labAnalyzer.notFound",
                    "No lab analyzer found for labAnalyzerId $labAnalyzerId"
                )
            }
        when (labAnalyzer.codeLis?.uppercase()) {
            "AU400" -> return au400.appendText(labAnalyzerId, rawText)
            "CELLDYN3200" -> cellDyn3200.appendText(labAnalyzerId, rawText)
            "CLINITEK_STATUS" -> clinitekStatus.appendText(labAnalyzerId, rawText)
            "ADVIA_CENTAUR_CP" -> return adviaCentaurCP.appendText(labAnalyzerId, rawText)
            "SENSACORE", "SENSACORE_HYPERTERMINAL" -> sensacoreParser.appendText(labAnalyzerId, rawText)
            "COBAS_C311" -> return cobasC311.appendText(labAnalyzerId, rawText)
            "COBAS_E411" -> return cobasE411.appendText(labAnalyzerId, rawText)
            else -> throw OperationException("labAnalyzer.notSupport", "Không tìm thấy máy xét nghiệm $labAnalyzerId")
        }
        return ""
    }

    @Transactional
    fun processTestResult(patientTestResult: LabTestResult) {
        val now = LocalDate.now()
        val prefix = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val sequence = patientTestResult.sequenceBarcode.split("-")[0]
        val sid = "${prefix}-${sequence}"
        val barcode = "${prefix}-${patientTestResult.sequenceBarcode}"

        val optional = hisJDBCTemplate.findPatientDTOBySid(sid)

        if (optional.isEmpty)
            return
        val patientDTO = optional.get();

        val age = now.year - patientDTO.yearOfBirth!!
        val sex = patientDTO.gender

        val labAnalyzerId = patientTestResult.labAnalyzerId

        val testResultMap = patientTestResult.testResultList.associateBy { it.code!! }

        val projections = specimenTestRepository.findAllServiceIdAndParameterIdByBarcode(barcode)
        val serviceIds = projections.map { it.serviceId!! }
        val parameterIds = projections.map { it.parameterId!! }
        val hostCodes = testResultMap.keys
        val serviceLabAnalyzers =
            serviceAnalyzerRefRangeRepository.findAllHostCodeByLabAnalyzerIdAndUnnestParameterIdAndServiceIdAndHostCodeIn(
                labAnalyzerId, parameterIds, serviceIds, hostCodes
            )

        val serviceRefRangeParam = PatientTestResultRequest().apply {
            this.age = age
            this.sex = sex
            this.testResults = serviceLabAnalyzers.map {
                ServiceParameterTestResultRequest().apply {
                    serviceId = it.serviceId
                    parameterId = it.parameterId
                    resultValue = testResultMap[it.hostCode]?.value
                }
            }
        }

        val referenceRanges = serviceAnalyzerRefRangeService.getRefRangeServiceParameter(serviceRefRangeParam)

        val specimen = specimenRepository.findBySid(sid).orElseThrow {
            NotFoundException("specimen.notFound", "specimen.notFound")
        }

        val testResults = referenceRanges.map { refRange ->
            TestResult().apply {
                orderId = specimen.registerOrderId
                serviceId = refRange.serviceId
                parameterId = refRange.parameterId
                typeData = refRange.typeData
                resultValue = refRange.resultValue
                unit = refRange.unit
                referenceRange = refRange.referenceRange
                abnormalFlag = refRange.abnormalFlag
            }
        }
        testResultRepository.saveAll(testResults)
        val lisTestResults = testResults.map { testResult ->
            modelMapper.map(testResult, TestResult2HisDTO::class.java)
        }
        eventPublisher.publishEvent(LisTestResult2HisEvent(barcode, lisTestResults))
    }

    // sid=20250805_12345;  sampleId = 12345-1
    fun processInquiry(labAnalyzerId: UUID, barcode: String): LabTestInquiry {
        val prefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        //sequence = 12345-1 -> 12345
        val delimiter = "-"
        val sequence = barcode.split(delimiter)[0]
        val sid = "${prefix}$delimiter${sequence}"
        val barcode = "${prefix}$delimiter${barcode}"
        specimenRepository.findBySid(sid)
            .orElseThrow { NotFoundException("specimen.notFound", "specimen $sid not found") }
        val projections = specimenTestRepository.findAllServiceIdAndParameterIdByBarcode(barcode)
        val serviceIds = projections.map { it.serviceId!! }
        val parameterIds = projections.map { it.parameterId!! }
        val hostCodes =
            serviceAnalyzerRefRangeRepository.findAllHostCodeByLabAnalyzerIdAndUnnestParameterIdAndServiceId(
                labAnalyzerId,
                parameterIds,
                serviceIds
            )

        return LabTestInquiry(null, null, null, hostCodes)
    }

    fun processEthernet(labAnalyzerId: UUID, rawText: String): String? {
        val labAnalyzer = hisJDBCTemplate.findMachineDTOByMachineId(labAnalyzerId)
            .orElseThrow {
                NotFoundException(
                    "labAnalyzer.notFound",
                    "No lab analyzer found for labAnalyzerId $labAnalyzerId"
                )
            }
        when (labAnalyzer.codeLis?.uppercase()) {
            "DXH500" -> return dxh500.appendText(labAnalyzerId, rawText)
            else -> throw OperationException("labAnalyzer.notSupport", "Không tìm thấy máy xét nghiệm $labAnalyzerId")
        }
        return ""
    }

}