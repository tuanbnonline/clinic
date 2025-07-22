//package vn.vld.business.lis.test_result
//
//import org.springframework.data.domain.Page
//import org.springframework.data.domain.Pageable
//import org.springframework.stereotype.Service
//import org.springframework.transaction.annotation.Transactional
//import vn.rananu.spring.mvc.exception.NotFoundException
//import vn.rananu.spring.mvc.mapper.ModelMapper
//import vn.vld.business.hms.ClsServiceResultHeaderRepository
//import vn.vld.business.hms.ClsServiceTestResultRepository
//import vn.vld.business.hms.HisPatientRepository
//import vn.vld.business.hms.ClsSpecimenRepository
//import vn.vld.business.hms.ClsSpecimenTestRepository
//import vn.vld.business.lis.LisOrderRepository
//import vn.vld.business.lis.LisResultTestRepository
//import vn.vld.business.lis.LisSpecimenRepository
//import vn.vld.business.lis.LisSpecimenTestRepository
//import vn.vld.business.lis.test_result.au400.AU400
//import vn.vld.business.lis.test_result.dto.CreationLabAnalyzerParam
//import vn.vld.business.lis.test_result.dto.LabAnalyzerResult
//import vn.vld.business.lis.test_result.dto.UpdateLabAnalyzerParam
//import vn.vld.business.system.LabAnalyzerRepository
//import vn.vld.business.system.ServiceLabAnalyzerRepository
//import vn.vld.business.system.ServiceParameterRepository
//import vn.vld.business.system.ServiceRefRangeRepository
//import vn.vld.entity.hms.ClsServiceResultHeader
//import vn.vld.entity.hms.ClsServiceResultHeaderStatus
//import vn.vld.entity.hms.ClsServiceResultTest
//import vn.vld.entity.lis.LisTestResult
//import vn.vld.entity.system.AbnormalFlag
//import vn.vld.entity.system.LabAnalyzer
//import vn.vld.entity.system.ResultValueType
//import vn.vld.entity.system.ServiceParameter
//import java.time.LocalDate
//
//@Service
//class TestResultService(
//    private val labAnalyzerRepository: LabAnalyzerRepository,
//    private val serviceRefRangeRepository: ServiceRefRangeRepository,
//    private val serviceLabAnalyzerRepository: ServiceLabAnalyzerRepository,
//    private val serviceParameterRepository: ServiceParameterRepository,
//    private val clsSpecimenRepository: ClsSpecimenRepository,
//    private val clsSpecimenTestRepository: ClsSpecimenTestRepository,
//    private val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository,
//    private val clsServiceTestResultRepository: ClsServiceTestResultRepository,
//    private val hisPatientRepository: HisPatientRepository,
//    private val lisOrderRepository: LisOrderRepository,
//    private val lisSpecimenRepository: LisSpecimenRepository,
//    private val lisSpecimenTestRepository: LisSpecimenTestRepository,
//    private val lisResultTestRepository: LisResultTestRepository,
//) {
//    val au400 = AU400(
//        this::processTestResult,
//        this::processInquiry
//    )
//
//
//
//    fun findById(id: Long): LabAnalyzer {
//        return labAnalyzerRepository.findById(id).orElseThrow { NotFoundException("No lab analyzer found for id $id") }
//    }
//
//    fun getById(id: Long): LabAnalyzerResult {
//        return modelMaper.toDTO(findById(id), LabAnalyzerResult::class.java)
//    }
//
//    fun findAll(pageable: Pageable): Page<LabAnalyzerResult> {
//        val page = labAnalyzerRepository.findAll(pageable)
//        return page.map { labAnalyzer ->
//            modelMaper.toDTO(labAnalyzer, LabAnalyzerResult::class.java)
//        }
//    }
//
//    @Transactional
//    fun create(param: CreationLabAnalyzerParam): LabAnalyzerResult {
//        var entity = modelMaper.toEntity(param, LabAnalyzer::class.java)
//        entity = labAnalyzerRepository.save(entity)
//        return modelMaper.toDTO(entity, LabAnalyzerResult::class.java)
//    }
//
//    @Transactional
//    fun update(param: UpdateLabAnalyzerParam): LabAnalyzerResult {
//        val entity = findById(param.id)
//        modelMaper.transferFields(param, entity)
//        return modelMaper.toDTO(entity, LabAnalyzerResult::class.java)
//    }
//
//    fun process(labAnalyzerId: Long, rawText: String): String? {
//        val labAnalyzer = findById(labAnalyzerId)
//        return when (labAnalyzer.codeLis) {
//            "AU400" -> au400.appendText(labAnalyzerId, rawText)
//            else -> throw NotFoundException("labAnalyzer $labAnalyzerId not found")
//        }
//    }
//
//    @Transactional
//    fun processTestResult(labTestResult: LabTestResult) {
//        val labAnalyzerId = labTestResult.labAnalyzerId
//        val specimenCode = labTestResult.specimenCode
//        val testResultList = labTestResult.testResultList
//
//
//        val labTestCodes = testResultList.map { it.code!! }
//
//        val serviceLabAnalyzerMap = serviceLabAnalyzerRepository.findAllByLabAnalyzerIdAndLabTestCodeIn(
//            labAnalyzerId, labTestCodes
//        ).associate { it -> it.parameterId to it.labTestCode }
//
//        val servRefRangeMap = serviceRefRangeRepository.findAllByParameterIdIn(
//            serviceLabAnalyzerMap.keys
//        ).associateBy { serviceLabAnalyzerMap[it.parameterId]!! }
//
//        val serviceParameterMap = serviceParameterRepository.findAllById(
//            serviceLabAnalyzerMap.keys
//        ).associateBy(ServiceParameter::id)
//
//        val specimen = lisSpecimenRepository.findByCode(specimenCode)
//            .orElseThrow { NotFoundException("specimen $specimenCode not found") }
//
//        val patientId = specimen.patientId!!
//        val patient = hisPatientRepository.findProjById(patientId)
//            .orElseThrow { NotFoundException("patient $patientId not found") }
//
//        val age = LocalDate.now().year - patient.yearOfBirth
//        val sex = patient.gender
//        val lisTestResults = testResultList.mapNotNull { testResult ->
//            val ref = servRefRangeMap[testResult.code] ?: return@mapNotNull null
//            val range = when {
//                !ref.splitData -> ref.generateRange
//                age < 15 -> ref.childRange
//                else -> when (Gender.parse(sex)) {
//                    Gender.MALE -> ref.maleRange
//                    Gender.FEMALE -> ref.femaleRange
//                    else -> null
//                }
//            }
//            val value = testResult.value
//            val abnormalFlag = when {
//                ref.typeData != ResultValueType.QUANTITATIVE && value == ref.generateValue -> AbnormalFlag.H
//                range != null && ref.typeData == ResultValueType.QUANTITATIVE -> range.getFlag(value!!.toFloat())
//                else -> null
//            }
//
//            val referenceRange = if (abnormalFlag == null) value else range.toString()
//            LisTestResult(
//                orderId = specimen.orderId!!,
//                serviceId = ref.serviceId,
//                parameterId = ref.parameterId,
//                typeData = ref.typeData,
//                resultValue = value,
//                unit = serviceParameterMap[ref.parameterId]?.unit,
//                referenceRange = referenceRange,
//                abnormalFlag = abnormalFlag,
//            )
//        }
//        lisResultTestRepository.saveAll(lisTestResults)
//
//        val lisOrder = lisOrderRepository.findById(specimen.orderId!!)
//            .orElseThrow { NotFoundException("Lis Order $specimenCode not found") }
//
//        var serviceResultHeader = ClsServiceResultHeader(
//            serviceGroupId = lisOrder.serviceGroupId,
//            orderId = lisOrder.id,
//            registerOrderNumber = lisOrder.registerOrderNumber,
//            deptOrder = lisOrder.deptOrder,
//            status = ClsServiceResultHeaderStatus.RECEIVED
//        )
//
//        serviceResultHeader = clsServiceResultHeaderRepository.save(serviceResultHeader)
//        val clsServiceTestResults = lisTestResults.map { lisTestResult ->
//            ClsServiceResultTest(
//                serviceHeaderId = serviceResultHeader.id,
//                serviceId = lisTestResult.serviceId,
//                parameterId = lisTestResult.parameterId,
//                typeData = lisTestResult.typeData,
//                resultValue = lisTestResult.resultValue,
//                unit = lisTestResult.unit,
//                referenceRange = lisTestResult.referenceRange,
//                abnormalFlag = lisTestResult.abnormalFlag,
//            )
//        }
//
//        clsServiceTestResultRepository.saveAll(clsServiceTestResults)
//
//    }
//
//
//    fun processInquiry(specimenCode: String): LabTestInquiry {
//        val specimen = lisSpecimenRepository.findByCode(specimenCode)
//            .orElseThrow { NotFoundException("specimen $specimenCode not found") }
//        val specimenTests = lisSpecimenTestRepository.findAllBySid(specimen.id!!)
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