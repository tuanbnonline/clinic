package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.event.Lis2ClsTestResultEvent
import vn.vietlife.outpatientservice.business.lis.entity.HBUServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenRepository
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenTestRepository
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import java.time.LocalDateTime

@Service
class HBUServiceTestResultService(
    private val specimenRepository: LabSpecimenRepository,
    private val labSpecimenTestRepository: LabSpecimenTestRepository,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val hbuServiceTestResultRepository: HBUServiceTestResultRepository,
    val modelMapper: ModelMapper,
    val objectMapper: ObjectMapper
) {
    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse> {
        return specimenRepository.searchTestResult(searchModel, pageable)
    }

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

    @Transactional
    fun saveTestResult(
        registerOrderNumber: String,
        param: HBUTestResultRequest
    ): BHUTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        modelMapper.map(param, serviceResultHeader)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.DRAFT
        val serviceTestResultParams = param.serviceTestResults?.flatMap {
            if (it.serviceParameters == null)
                listOf(it)
            else it.serviceParameters!!
        }

        val serviceTestResultMap = serviceTestResultParams!!.associateBy { it.testId!! }
        val clsSpecimen = specimenRepository.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
            .orElseThrow { NotFoundException("SpecimenNotFoundException", "SpecimenNotFoundException") }


        val clsServiceTestResults = hbuServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
        if (clsServiceTestResults.isNotEmpty()) {
            clsServiceTestResults.forEach {
                val serviceTestResult = serviceTestResultMap[it.id]
                it.status = ServiceResultTestStatus.DRAFT
                it.resultValue = serviceTestResult?.resultValue
            }
        } else {
            val serviceTestResults = serviceTestResultParams.map {
                modelMapper.map(it, HBUServiceTestResult::class.java).apply {
                    resultHeaderId = serviceResultHeader.id
                    status = ServiceResultTestStatus.DRAFT
                }
            }
            hbuServiceTestResultRepository.saveAll(serviceTestResults)
        }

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
        var tsProjections = hbuServiceTestResultRepository.findAllProjByResultHeaderId(serviceResultHeader.id!!)
        if (tsProjections.isEmpty()) {
            tsProjections =
                labSpecimenTestRepository.findAllByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        }

        val testResultMap = tsProjections.groupBy { it ->
            HBUServiceHBUTestResult()
                .apply {
                    modelMapper.map(it, this)
                }
        }
        dto.serviceTestResults = testResultMap.keys.map { key ->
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

        return dto
    }

    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmResult(registerOrderNumber: String): BHUTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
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
    fun updateTestParameter(
        param: HBUTestParameterRequest,
    ): List<ServiceParameterTestResultProjection> {
        val testIds = param.testIds
        val serviceTestResults = hbuServiceTestResultRepository.findAllByIdIn(testIds);
        serviceTestResults.forEach {
            it.status = param.status
        }
        return hbuServiceTestResultRepository.findAllByTestId(testIds)
    }
}
