package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.event.HBUPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.Lis2ClsTestResultEvent
import vn.vietlife.outpatientservice.business.lis.entity.HBUServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTestStatus
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenRepository
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenTestJDBCTemplate
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenTestRepository
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.FileClient
import vn.vietlife.utils.feign.LisClient
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignRequest
import vn.vietlife.utils.feign.dto.ServiceParameterFeignRequest
import java.time.LocalDateTime

@Service
class HBUServiceTestResultService(
    private val specimenRepository: LabSpecimenRepository,
    private val labSpecimenTestRepository: LabSpecimenTestRepository,
    private val labSpecimenTestJDBCTemplate: LabSpecimenTestJDBCTemplate,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val hbuServiceTestResultJDBCTemplate: HBUServiceTestResultJDBCTemplate,
    val hbuServiceTestResultRepository: HBUServiceTestResultRepository,
    val lisClient: LisClient,
    val fileClient: FileClient,
    val modelMapper: ModelMapper,
    val objectMapper: ObjectMapper
) {
    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse> {
        return specimenRepository.searchTestResult(searchModel, pageable)
    }


    //Tu Lis-service do ve
    @EventListener
    fun onLis2ClsTestResultEvent(event: Lis2ClsTestResultEvent) {
        val param = objectMapper.readValue(event.json, LisHbuResult::class.java)
        val serviceResultHeader = clsServiceResultHeaderService.findBySid(param.sid)
        param.testResults?.map {
            modelMapper.map(it, HBUServiceTestResult::class.java).apply {
                resultHeaderId = serviceResultHeader.id
                status = ServiceResultTestStatus.DRAFT
            }
        }?.let {
            hbuServiceTestResultRepository.saveAll(it)
        }
    }

    @EventListener
    fun onHBUPrescribedServiceEvent(event: HBUPrescribedServiceEvent) {
        event.prescribedServices.map {
            val specimenTests = labSpecimenTestRepository.findAllBySid(it.sid)
            specimenTests.map { specimenTest ->
                modelMapper.map(specimenTest, HBUServiceTestResult::class.java).apply {
                    id = null
                    resultHeaderId = it.resultHeaderId
                    status = ServiceResultTestStatus.DRAFT
                }
            }
        }.flatMap { it }.let {
            hbuServiceTestResultRepository.saveAll(it)
        }
    }

    @Transactional
    fun saveTestResult(
        registerOrderNumber: String,
        param: HBUTestResultRequest,
        attachFile: List<MultipartFile>?
    ): BHUTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        modelMapper.map(param, serviceResultHeader)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.DRAFT
//        val serviceTestResultParams = param.serviceTestResults?.flatMap {
//            if (it.serviceParameters == null)
//                listOf(it)
//            else it.serviceParameters!!
//        }
//
//        val serviceTestResultMap = serviceTestResultParams!!.associateBy { it.testId!! }
        val clsSpecimen = specimenRepository.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
            .orElseThrow { NotFoundException("SpecimenNotFoundException", "SpecimenNotFoundException") }


        val clsServiceTestResults = hbuServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
//        if (clsServiceTestResults.isNotEmpty()) {
//            clsServiceTestResults.forEach {
//                val serviceTestResult = serviceTestResultMap[it.id]
//                it.status = ServiceResultTestStatus.DRAFT
//                it.resultValue = serviceTestResult?.resultValue
//            }
//        } else {
//            val serviceTestResults = serviceTestResultParams.map {
//                modelMapper.map(it, HBUServiceTestResult::class.java).apply {
//                    resultHeaderId = serviceResultHeader.id
//                    status = ServiceResultTestStatus.DRAFT
//                }
//            }
//            hbuServiceTestResultRepository.saveAll(serviceTestResults)
//        }

        val clsSpecimenTests = labSpecimenTestRepository.findAllBySid(clsSpecimen.sid!!)
        clsSpecimenTests.forEach {
            it.resultAt = LocalDateTime.now()
        }

        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    fun findTestResultDetailByRegisterOrderNumber(
        registerOrderNumber: String
    ): BHUTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )

        val dto = modelMapper.map(serviceResultHeader, BHUTestResultResponse::class.java)
        val clsSpecimen = specimenRepository.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
            .orElseThrow { NotFoundException("SpecimenNotFoundException", "SpecimenNotFoundException") }
        dto.collectedAt = clsSpecimen.collectedAt
        return dto
    }

    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }


    @Transactional
    fun deliveryResult(registerOrderNumber: String): BHUTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )

        val allConfirmed = hbuServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedAt = LocalDateTime.now()
        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun confirmTestServiceParameter(
        registerOrderNumber: String,
        param: HBUTestParameterRequest,
    ) {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        modelMapper.map(param, serviceResultHeader)
        val serviceParameterTestResults = param.serviceTestResults?.flatMap {
            if (it.serviceParameters == null)
                listOf(it)
            else it.serviceParameters!!
        } as List<HBUServiceParameterTestResult>

        val serviceTestResultMap = serviceParameterTestResults.associateBy { it.testId!! }

        val hbuServiceTestResults = hbuServiceTestResultRepository.findAllByIdIn(serviceTestResultMap.keys)

        val serviceParameters = serviceParameterTestResults.map {
            ServiceParameterFeignRequest().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                value = it.resultValue
            }
        }
        val patient =
            clsServiceResultHeaderService.findPatientDTOByRegisterOrderId(serviceResultHeader.registerOrderId!!)

        val serviceRefRanges = lisClient.findAllRefRangeByServiceParameter(
            RefRangeServiceParameterFeignRequest().apply {
                age = patient.getAge()
                sex = patient.getSex()
                this.serviceParameters = serviceParameters
            }
        ).run {
            if (status == HttpStatus.OK.value()) data!! else emptyList()
        }

        val serviceRefRangeMap = serviceRefRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        hbuServiceTestResults.forEach {
            val key = "${it.serviceId}${it.parameterId}"
            it.apply {
                resultValue = serviceTestResultMap[it.id]?.resultValue
                status = ServiceResultTestStatus.CONFIRM
                abnormalFlag = serviceRefRangeMap[key]?.abnormalFlag
            }
        }

        val serviceIdParameterIdList = serviceParameterTestResults.map {
            if (it.parameterId != null)
                "${it.serviceId}${it.parameterId}"
            else
                it.serviceId.toString()
        }

        val clsSpecimen = specimenRepository.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
            .orElseThrow { NotFoundException("SpecimenNotFoundException", "SpecimenNotFoundException") }

        val clsSpecimenTests = labSpecimenTestRepository.findAllBySidAndConcatServiceIdAndParameterIdIn(
            clsSpecimen.sid!!,
            serviceIdParameterIdList
        )
        clsSpecimenTests.forEach {
            it.resultAt = LocalDateTime.now()
            it.status = SpecimenTestStatus.CONFIRM
        }
//        return findAllTestServiceParameterByRegisterOrderNumber(registerOrderNumber)
    }

    fun findAllTestServiceParameterByRegisterOrderNumber(registerOrderNumber: String): List<HBUServiceHBUTestResult> {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )

        var tsProjections = hbuServiceTestResultJDBCTemplate.findAllProjByResultHeaderId(serviceResultHeader.id!!)
//        if (tsProjections.isEmpty()) {
//            tsProjections =
//                labSpecimenTestJDBCTemplate.findAllByRegisterOrderId(serviceResultHeader.registerOrderId!!)
//
//            val serviceParameters = tsProjections.map {
//                ServiceParameterFeignRequest().apply {
//                    serviceId = it.serviceId
//                    parameterId = it.parameterId
//                }
//            }
//            val patient =
//                clsServiceResultHeaderService.findPatientDTOByRegisterOrderId(serviceResultHeader.registerOrderId!!)
//
//            val serviceRefRanges = lisClient.findAllRefRangeByServiceParameter(
//                RefRangeServiceParameterFeignRequest().apply {
//                    age = patient.getAge()
//                    sex = patient.getSex()
//                    this.serviceParameters = serviceParameters
//                }
//            ).run {
//                if (status == HttpStatus.OK.value()) data else emptyList()
//            }
//
//            val tsProjectionMap = tsProjections.associateBy { "${it.serviceId}${it.parameterId}" }
//
//            serviceRefRanges?.forEach { serviceRefRange ->
//                val key = "${serviceRefRange.serviceId}${serviceRefRange.parameterId}"
//                val tsProjection = tsProjectionMap[key]
//                tsProjection?.referenceRange = serviceRefRange.referenceRange
//                tsProjection?.unit = serviceRefRange.unit
//            }
//        }

        val testResultMap = tsProjections.groupBy { tsProjection ->
            HBUServiceHBUTestResult()
                .apply {
                    modelMapper.map(tsProjection, this)
                }
        }
        val testServiceParameters = testResultMap.keys.map { key ->
            if (key.testParameter == false)
                key
            else {
                key.serviceParameters = testResultMap[key]?.map { projection ->
                    modelMapper.map(
                        projection,
                        HBUServiceParameterTestResult::class.java
                    )
                }
                key.apply {
                    testId = null
                    resultValue = null
                    resultAt = null
                    referenceRange = null
                    unit = null
                    status = null
                    labAnalyzerCode = null
                    typeData = null
                    abnormalFlag = null
                }
            }
        }
        return testServiceParameters
    }
}
