package vn.vietlife.outpatientservice.business.cls.hematology_biochemistry_urinalysis

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.ClsServiceTestResultRepository
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenRepository
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenTestRepository
import vn.vietlife.outpatientservice.business.cls.ServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.dto.*
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.HBUServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultTestStatus
import vn.vietlife.utils.exception.NotFoundException
import java.time.LocalDateTime

@Service
class HBUServiceTestResultService(
    val clsSpecimenRepository: ClsSpecimenRepository,
    val clsSpecimenTestRepository: ClsSpecimenTestRepository,
    val serviceResultHeaderService: ServiceResultHeaderService,
    val clsServiceTestResultRepository: ClsServiceTestResultRepository,
    val modelMapper: ModelMapper
) {
    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse> {
        return clsSpecimenRepository.searchTestResult(searchModel, pageable)
    }

    @Transactional
    fun saveTestResult(
        registerOrderNumber: String,
        param: HBUTestResultRequest
    ): BHUTestResultResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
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
        val clsSpecimen = clsSpecimenRepository.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
            .orElseThrow { NotFoundException("SpecimenNotFoundException", "SpecimenNotFoundException") }


        val clsServiceTestResults = clsServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
        if (clsServiceTestResults.isNotEmpty()) {
            clsServiceTestResults.forEach {
                val serviceTestResult = serviceTestResultMap[it.id]
                it.status = ServiceResultTestStatus.DRAFT
                it.resultValue = serviceTestResult?.resultValue
            }
        } else {
            val clsServiceResultTests = serviceTestResultParams.map {
                val HBUServiceTestResult = modelMapper.map(it, HBUServiceTestResult::class.java)
                HBUServiceTestResult.serviceHeaderId = serviceResultHeader.id
                HBUServiceTestResult.status = ServiceResultTestStatus.DRAFT
                HBUServiceTestResult
            }
            clsServiceTestResultRepository.saveAll(clsServiceResultTests)
        }

        val clsSpecimenTests = clsSpecimenTestRepository.findAllBySid(clsSpecimen.sid)
        clsSpecimenTests.forEach {
            it.resultAt = LocalDateTime.now()
        }

        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    fun findTestResultDetailByRegisterOrderNumber(
        registerOrderNumber: String
    ): BHUTestResultResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )

        val dto = modelMapper.map(serviceResultHeader, BHUTestResultResponse::class.java)
        var tsProjections = clsServiceTestResultRepository.findAllProjByServiceHeaderId(serviceResultHeader.id!!)
        if (tsProjections.isEmpty()) {
            tsProjections =
                clsSpecimenTestRepository.findAllByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        }

        val testResultMap = tsProjections.groupBy { it ->
            ServiceTestResult().apply {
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
                        ServiceParameterTestResult::class.java
                    )
                }
                key.apply {
                    testId = null
                    resultValue = null
                    resultAt = null
                    referenceRage = null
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
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String): BHUTestResultResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )

//        if (serviceResultHeader.status != ClsServiceResultHeaderStatus.CONFIRMED)
//            throw ServiceResultHeaderNotFoundException()
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedAt = LocalDateTime.now()
        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun updateTestParameter(
        param: TestParameterRequest,
    ): List<ServiceParameterTestResultProjection> {
        val testIds = param.testIds
        val serviceTestResults = clsServiceTestResultRepository.findAllByIdIn(testIds);
        serviceTestResults.forEach {
            it.status = param.status
        }
        return clsServiceTestResultRepository.findAllByTestId(testIds)
    }
}
