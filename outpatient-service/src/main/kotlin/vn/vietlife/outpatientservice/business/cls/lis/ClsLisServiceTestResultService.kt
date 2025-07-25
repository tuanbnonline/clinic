package vn.vietlife.outpatientservice.business.cls.lis

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderRepository
import vn.vietlife.outpatientservice.business.cls.ClsServiceTestResultRepository
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenRepository
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenTestRepository
import vn.vietlife.outpatientservice.business.cls.dto.*
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultTest
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultTestStatus
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import java.time.LocalDateTime

@Service
class ClsLisServiceTestResultService(
    val clsSpecimenRepository: ClsSpecimenRepository,
    val clsSpecimenTestRepository: ClsSpecimenTestRepository,
    val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository,
    val clsServiceTestResultRepository: ClsServiceTestResultRepository,
    val modelMapper: ModelMapper
) {
    fun searchTestResult(searchModel: TestResultSearch, pageable: Pageable): Page<TestResultSearchResponse> {
        return clsSpecimenRepository.searchTestResult(searchModel, pageable)
    }

    @Transactional
    fun saveTestResult(
        registerOrderNumber: String,
        param: TestResultRequest
    ): TestResultDetailResponse {
        val serviceResultHeader =
            clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceResultHeader.notFound",
                    "serviceResultHeader by registerOrderNumber not found",
                )
            }
        modelMapper.map(param, serviceResultHeader)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.DRAFT
        val serviceTestResultParams = param.serviceTestResults?.flatMap {
            if (it.serviceParameters == null)
                listOf(it)
            else it.serviceParameters!!
        }

        val serviceTestResultMap = serviceTestResultParams!!.associateBy { it.testId!! }
        val clsSpecimen = clsSpecimenRepository.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
            .orElseThrow { SpecimenNotFoundException("SpecimenNotFoundException", "SpecimenNotFoundException") }


        val clsServiceTestResults = clsServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
        if (clsServiceTestResults.isNotEmpty()) {
            clsServiceTestResults.forEach {
                val serviceTestResult = serviceTestResultMap[it.id]
                it.status = ClsServiceResultTestStatus.DRAFT
                it.resultValue = serviceTestResult?.resultValue
            }
        } else {
            val clsServiceResultTests = serviceTestResultParams.map {
                val clsServiceResultTest = modelMapper.map(it, ClsServiceResultTest::class.java)
                clsServiceResultTest.serviceHeaderId = serviceResultHeader.id
                clsServiceResultTest.status = ClsServiceResultTestStatus.DRAFT
                clsServiceResultTest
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
    ): TestResultDetailResponse {
        val serviceResultHeader =
            clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceResultHeader.notFound",
                    "serviceResultHeader by registerOrderNumber not found",
                )
            }


        val dto = modelMapper.map(serviceResultHeader, TestResultDetailResponse::class.java)
        var testResultProjs = clsServiceTestResultRepository.findAllProjByServiceHeaderId(serviceResultHeader.id!!)
        if (testResultProjs.isEmpty()) {
            testResultProjs =
                clsSpecimenTestRepository.findAllByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        }

        val testResultMap = testResultProjs.groupBy { it ->
            ServiceTestResult().apply {
                modelMapper.map(it, this)
            }
        }
        dto.serviceTestResults = testResultMap.keys.map { key ->
            if (key.hasParameter == false)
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
    fun confirmResult(registerOrderNumber: String): TestResultDetailResponse {
        val serviceResultHeader =
            clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceResultHeader.notFound",
                    "serviceResultHeader by registerOrderNumber not found",
                )
            }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String): TestResultDetailResponse {
        val serviceResultHeader =
            clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceResultHeader.notFound",
                    "serviceResultHeader by registerOrderNumber not found",
                )
            }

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
