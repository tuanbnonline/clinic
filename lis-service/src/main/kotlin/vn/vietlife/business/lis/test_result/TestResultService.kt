package vn.vietlife.business.lis.test_result

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.business.lis.LisResultTestRepository
import vn.vietlife.business.lis.SpecimenRepository
import vn.vietlife.business.lis.SpecimenTestRepository
import vn.vietlife.business.lis.entity.TestResult
import vn.vietlife.business.lis.test_result.au400.AU400
import vn.vietlife.business.system.LabAnalyzerRepository
import vn.vietlife.business.system.service_parameter.ServiceLabAnalyzerRepository
import vn.vietlife.business.system.entity.LabAnalyzer
import vn.vietlife.business.system.ref_range.ServiceParameterRequest
import vn.vietlife.business.system.ref_range.ServiceRefRangeRequest
import vn.vietlife.business.system.ref_range.ServiceRefRangeService
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.collections.get

@Service
class TestResultService(
    private val labAnalyzerRepository: LabAnalyzerRepository,
    private val serviceLabAnalyzerRepository: ServiceLabAnalyzerRepository,
    private val specimenRepository: SpecimenRepository,
    private val specimenTestRepository: SpecimenTestRepository,
    val serviceRefRangeService: ServiceRefRangeService,
    private val lisResultTestRepository: LisResultTestRepository,
    private val adminClient: AdminClient
) {
    val au400 = AU400(
        this::processTestResult,
        this::processInquiry
    )


    fun findById(id: UUID): LabAnalyzer {
        return labAnalyzerRepository.findById(id)
            .orElseThrow { NotFoundException("", "No lab analyzer found for id $id") }
    }

    fun process(labAnalyzerId: UUID, rawText: String): String? {
        val labAnalyzer = findById(labAnalyzerId)
        return when (labAnalyzer.codeLis) {
            "AU400" -> au400.appendText(labAnalyzerId, rawText)
            else -> throw OperationException("labAnalyzer.notSupport", "labAnalyzer $labAnalyzerId not found")
        }
    }

    @Transactional
    fun processTestResult(labTestResult: LabTestResult) {
        val age = labTestResult.age
        val sex = labTestResult.sex
        val labAnalyzerId = labTestResult.labAnalyzerId
        labTestResult.sid
        val testResultList = labTestResult.testResultList


        val testResultMap = testResultList.associateBy { it.code!! }


        val serviceLabAnalyzers = serviceLabAnalyzerRepository.findAllByLabAnalyzerIdAndLabTestCodeIn(
            labAnalyzerId, testResultMap.keys
        )


        val serviceRefRangeParam = ServiceRefRangeRequest().apply {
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

        val referenceRanges = serviceRefRangeService.getReferenceRangeAndAbnormalFlag(serviceRefRangeParam)
        val prefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        val sid = "${prefix}_${labTestResult.sid}"
        val specimen = specimenRepository.findBySid(sid).orElseThrow {
            NotFoundException("specimen.notFound", "specimen.notFound")
        }
        val serviceIds = serviceLabAnalyzers.map { it.serviceId!! }.toSet().toList()
        val serviceParameters = adminClient.getAllServiceParameterByServiceIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data else throw OperationException(
                "notFound",
                "serviceIds.notFound"
            )
        }
        val serviceParameterMap = serviceParameters?.associateBy { "${it.serviceId}${it.id}" }
        val lisTestResults = referenceRanges.map { refRange ->
            TestResult().apply {
                orderId = specimen.orderId
                serviceId = refRange.serviceId
                parameterId = refRange.parameterId
                typeData = refRange.typeDate
                resultValue = refRange.value
                unit = refRange.unit
                referenceRange = refRange.referenceRange
                abnormalFlag = refRange.abnormalFlag
            }
        }
        lisResultTestRepository.saveAll(lisTestResults)

    }


    fun processInquiry(sidSuffix: String): LabTestInquiry {
        val prefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        val sid = "${prefix}_${sidSuffix}"
        val specimen = specimenRepository.findBySid(sid)
            .orElseThrow { NotFoundException("specimen.notFound", "specimen $sid not found") }
        val specimenTests = specimenTestRepository.findAllBySid(specimen.sid!!)
        val serviceId_parameterIdList = specimenTests.map { "${it.serviceId}${it.parameterId}" }
        val projectionMap = serviceLabAnalyzerRepository
            .findAllByParameterIdInAndLabAnalyzerId(
                serviceId_parameterIdList,
                specimen.labAnalyzerId!!
            )
            .associate { it -> it.parameterId to it.labTestCode!! }

        return LabTestInquiry(null, null, null, projectionMap.values.toList())
    }

}