//package vn.vld.business.lis.test_result
//
//import org.springframework.stereotype.Service
//import org.springframework.transaction.annotation.Transactional
//import vn.vietlife.utils.exception.NotFoundException
//import vn.vietlife.utils.exception.OperationException
//import vn.vld.business.hms.ClsServiceResultHeaderRepository
//import vn.vld.business.hms.ClsServiceTestResultRepository
//import vn.vld.business.hms.HisPatientRepository
//import vn.vld.business.lis.LisOrderRepository
//import vn.vld.business.lis.LisResultTestRepository
//import vn.vld.business.lis.SpecimenRepository
//import vn.vld.business.lis.SpecimenTestRepository
//import vn.vld.business.lis.entity.TestResult
//import vn.vld.business.lis.test_result.au400.AU400
//import vn.vld.business.system.ClsServiceParameterService
//import vn.vld.business.system.LabAnalyzerRepository
//import vn.vld.business.system.ServiceLabAnalyzerRepository
//import vn.vld.business.system.ServiceParameter
//import vn.vld.business.system.ServiceRefRangeDTO
//import vn.vld.business.system.ServiceRefRangeRepository
//import vn.vld.business.system.ServiceRefRangeService
//import vn.vld.business.system.entity.LabAnalyzer
//import vn.vld.entity.hms.ClsServiceResultHeader
//import vn.vld.entity.hms.ClsServiceResultHeaderStatus
//import vn.vld.entity.hms.ClsServiceResultTest
//import vn.vld.entity.lis.LisTestResult
//import vn.vld.entity.system.ServiceParameter
//import vn.vld.shared.AbnormalFlag
//import vn.vld.shared.ResultValueType
//import java.time.LocalDate
//
//@Service
//class TestResultService(
//    private val labAnalyzerRepository: LabAnalyzerRepository,
//    private val serviceLabAnalyzerRepository: ServiceLabAnalyzerRepository,
//    private val clsServiceParameterService: ClsServiceParameterService,
//    private val specimenRepository: SpecimenRepository,
//    private val specimenTestRepository: SpecimenTestRepository,
//    val serviceRefRangeService: ServiceRefRangeService,
//    private val lisOrderRepository: LisOrderRepository,
//    private val lisResultTestRepository: LisResultTestRepository,
//) {
//    val au400 = AU400(
//        this::processTestResult,
//        this::processInquiry
//    )
//
//
//    fun findById(id: Long): LabAnalyzer {
//        return labAnalyzerRepository.findById(id)
//            .orElseThrow { NotFoundException("", "No lab analyzer found for id $id") }
//    }
//
//    fun process(labAnalyzerId: Long, rawText: String): String? {
//        val labAnalyzer = findById(labAnalyzerId)
//        return when (labAnalyzer.codeLis) {
//            "AU400" -> au400.appendText(labAnalyzerId, rawText)
//            else -> throw OperationException("labAnalyzer.notSupport", "labAnalyzer $labAnalyzerId not found")
//        }
//    }
//
//    @Transactional
//    fun processTestResult(labTestResult: LabTestResult) {
//        val age = labTestResult.age
//        val sex = labTestResult.sex
//        val labAnalyzerId = labTestResult.labAnalyzerId
//        val sid = labTestResult.sid
//        val testResultList = labTestResult.testResultList
//
//
//        val testResultMap = testResultList.associateBy { it.code!! }
//
//
//        val serviceLabAnalyzers = serviceLabAnalyzerRepository.findAllByLabAnalyzerIdAndLabTestCodeIn(
//            labAnalyzerId, testResultMap.keys
//        )
//
//        var serviceParameters = serviceLabAnalyzers.map {
//            ServiceParameter().apply {
//                serviceId = it.serviceId
//                parameterId = it.parameterId
//                value = testResultMap[it.labTestCode]?.value
//            }
//        }
//
//        val serviceRefRangeParam = ServiceRefRangeDTO().apply {
//            this.age = age
//            this.age = age
//            this.serviceParameters = serviceParameters
//        }
//
//        serviceParameters = serviceRefRangeService.getReferenceRangeAndAbnormalFlag(serviceRefRangeParam)
//        val specimen = specimenRepository.findBySid(labTestResult.sid).orElseThrow {
//            NotFoundException("specimen.notFound", "specimen.notFound")
//        }
//        val lisTestResults = serviceParameters.map {
//            TestResult(
//                orderId = specimen.orderId!!,
//                serviceId = it.serviceId,
//                parameterId = it.parameterId,
////                typeData = ref.typeData,
//                resultValue = it.value,
//                unit = serviceParameterMap[ref.parameterId]?.unit,
//                referenceRange = referenceRange,
//                abnormalFlag = abnormalFlag,
//            )
//        }
//        lisResultTestRepository.saveAll(lisTestResults)
//
//    }
//
//
//    fun processInquiry(sid: String): LabTestInquiry {
//        val specimen = specimenRepository.findBySid(sid)
//            .orElseThrow { NotFoundException("specimen $sid not found") }
//        val specimenTests = specimenTestRepository.findAll(specimen.id!!)
//        val parameterIds = specimenTests.map { it.parameterId!! }
//        val projectionMap = serviceLabAnalyzerRepository
//            .findAllByParameterIdInAndLabAnalyzerId(
//                parameterIds,
//                specimen.labAnalyzerId!!
//            )
//            .associate { it -> it.parameterId to it.labTestCode!! }
//        return LabTestInquiry("F", 65, 9, projectionMap.values.toList())
//    }
//
//
//}