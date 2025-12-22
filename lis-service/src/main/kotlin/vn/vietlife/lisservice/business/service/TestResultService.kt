package vn.vietlife.lisservice.business.service

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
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
import vn.vietlife.lisservice.business.lab_analyzer.au400.AU400
import vn.vietlife.lisservice.business.lab_analyzer.cobase411.CobasE411
import vn.vietlife.lisservice.business.lab_analyzer.dxh500.DxH500
import vn.vietlife.lisservice.business.lab_analyzer.sensacore.SensacoreParser
import vn.vietlife.lisservice.business.repository.SpecimenRepository
import vn.vietlife.lisservice.business.repository.SpecimenTestRepository
import vn.vietlife.lisservice.business.system.ref_range.RefRangeServiceParameterRequest
import vn.vietlife.lisservice.business.system.ref_range.ServiceParameterRequest
import vn.vietlife.lisservice.business.system.ref_range.ServiceRefRangeService
import vn.vietlife.lisservice.business.system.service_lab_analyzer.ServiceLabAnalyzerRepository
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.AdminClient
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.collections.get

@Service
class TestResultService(
    val eventPublisher: ApplicationEventPublisher,
    private val serviceLabAnalyzerRepository: ServiceLabAnalyzerRepository,
    private val specimenRepository: SpecimenRepository,
    private val specimenTestRepository: SpecimenTestRepository,
    val serviceRefRangeService: ServiceRefRangeService,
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
            "COBAS_C311" ->return cobasC311.appendText(labAnalyzerId, rawText)
            "COBAS_E411" ->return cobasE411.appendText(labAnalyzerId, rawText)
            else -> throw OperationException("labAnalyzer.notSupport", "labAnalyzer $labAnalyzerId not found")
        }
        return ""
    }

    @Transactional
    fun processTestResult(labTestResult: LabTestResult) {
        val now = LocalDate.now()
        val prefix = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val sequence = labTestResult.sampleId.split("-")[0]
        val sid = "${prefix}-${sequence}"
        val barcode = "${prefix}-${labTestResult.sampleId}"

        val optional = hisJDBCTemplate.findPatientDTOBySid(sid)

        if (optional.isEmpty)
            return
        val patientDTO = optional.get();

        val age = now.year - patientDTO.yearOfBirth!!
        val sex = patientDTO.gender

        val labAnalyzerId = labTestResult.labAnalyzerId

        val testResultList = labTestResult.testResultList

        val testResultMap = testResultList.associateBy { it.code!! }

        val serviceLabAnalyzers = serviceLabAnalyzerRepository.findAllByLabAnalyzerIdAndLabTestCodeIn(
            labAnalyzerId, testResultMap.keys
        )

        val serviceRefRangeParam = RefRangeServiceParameterRequest().apply {
            this.age = age
            this.sex = sex
            this.serviceParameters = serviceLabAnalyzers.map {
                ServiceParameterRequest().apply {
                    serviceId = it.serviceId
                    parameterId = it.parameterId
                    value = testResultMap[it.labTestCode]?.value
                }
            }
        }

        val referenceRanges = serviceRefRangeService.getRefRangeServiceParameter(serviceRefRangeParam)

        val specimen = specimenRepository.findBySid(sid).orElseThrow {
            NotFoundException("specimen.notFound", "specimen.notFound")
        }
        val serviceIds = serviceLabAnalyzers.map { it.serviceId!! }.toSet().toList()
        val serviceParameters = adminClient.getAllServiceParameterByServiceIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data.content else throw OperationException(
                "notFound",
                "serviceIds.notFound"
            )
        }
        val serviceParameterMap = serviceParameters.associateBy { "${it.serviceId}${it.id}" }
        val testResults = referenceRanges.map { refRange ->
            TestResult().apply {
                orderId = specimen.orderId
                serviceId = refRange.serviceId
                parameterId = refRange.parameterId
                typeData = refRange.typeData
                resultValue = refRange.value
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
    fun processInquiry(labAnalyzerId: UUID, sampleId: String): LabTestInquiry {
        val prefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        //sequence = 12345-1 -> 12345
        val sequence = sampleId.split("-")[0]
        val sid = "${prefix}-${sequence}"
        val barcode = "${prefix}-${sampleId}"
        val specimen = specimenRepository.findBySid(sid)
            .orElseThrow { NotFoundException("specimen.notFound", "specimen $sid not found") }
        val specimenTests = specimenTestRepository.findAllByBarcode(barcode)
        val serviceId_parameterIdList = specimenTests.map { "${it.serviceId}${it.parameterId}" }
        val projectionMap = serviceLabAnalyzerRepository
            .findAllByLabAnalyzerIdAndConcatServiceIdAndParameterIdIn(
                labAnalyzerId,
                serviceId_parameterIdList
            )
            .associate { it -> it.parameterId to it.labTestCode!! }
        return LabTestInquiry(null, null, null, projectionMap.values.toList())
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
            "DXH500" ->return dxh500.appendText(labAnalyzerId, rawText)
            else -> throw OperationException("labAnalyzer.notSupport", "labAnalyzer $labAnalyzerId not found")
        }
        return ""
    }

}