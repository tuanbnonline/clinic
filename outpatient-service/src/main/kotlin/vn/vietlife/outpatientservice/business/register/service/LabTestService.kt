package vn.vietlife.outpatientservice.business.register.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.register.dto.labtest.*
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsServiceResultTestStatus
import vn.vietlife.outpatientservice.business.register.entity.cls.SpecimenStatus
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.ClsServiceResultHeaderRepository
import vn.vietlife.outpatientservice.business.register.repository.ClsServiceTestResultRepository
import vn.vietlife.outpatientservice.business.register.repository.ClsSpecimenRepository
import vn.vietlife.outpatientservice.business.register.repository.ClsSpecimenTestRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterOrderRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import java.time.LocalDateTime

@Service
class LabTestService(
    val clsSpecimenRepository: ClsSpecimenRepository,
    val clsSpecimenTestRepository: ClsSpecimenTestRepository,
    val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository,
    val clsServiceTestResultRepository: ClsServiceTestResultRepository,
    val registerOrderRepository: RegisterOrderRepository,
    val registerServiceRepository: RegisterServiceRepository,
    val modelMapper: ModelMapper
) {
    fun waitingTestSearch(searchModel: WaitingTestSearch, pageable: Pageable): Page<WaitingTestSearchResponse> {
        return clsSpecimenRepository.searchWaitingTest(searchModel, pageable)
    }

    fun findSpecimenReceptionBySid(sid: String): SpecimenReceptionResponse {
        return clsSpecimenRepository.findSpecimenReception(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }
    }

    fun findAllPrescribedServiceReception(
        registerCode: String,
        pageable: Pageable
    ): Page<PrescribedServiceReceptionResponse> {
        return registerServiceRepository.findAllPrescribedServiceReception(registerCode, pageable)

    }

    @Transactional
    fun collectSpecimen(sid: String, param: SpecimenReceptionRequest): SpecimenReceptionResponse {
        val specimen = clsSpecimenRepository.findBySidAndIsDeletedFalseAndIsActiveTrue(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        specimen.collectedAt = LocalDateTime.now()
        return clsSpecimenRepository.findSpecimenReception(sid).get()
    }

    fun searchTestResult(searchModel: TestResultSearch, pageable: Pageable): Page<TestResultSearchResponse> {
        return clsSpecimenRepository.searchTestResult(searchModel, pageable)
    }

    @Transactional
    fun saveTestResult(registerOrderNumber: String, param: TestResultRequest): TestResultDetailResponse {
        val serviceResultHeader =
            clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceResultHeader.notFound",
                    "serviceResultHeader by registerOrderNumber not found",
                )
            }
        modelMapper.map(param, serviceResultHeader)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.DRAFT
        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    fun findTestResultDetailByRegisterOrderNumber(registerOrderNumber: String): TestResultDetailResponse {
        val serviceResultHeader =
            clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceResultHeader.notFound",
                    "serviceResultHeader by registerOrderNumber not found",
                )
            }


        val dto = modelMapper.map(serviceResultHeader, TestResultDetailResponse::class.java)
        val serviceResultTests = clsServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
        if (serviceResultTests.isEmpty()) {
            val specimenTests =
                clsSpecimenTestRepository.findAllByRegisterOrderId(serviceResultHeader.registerOrderId!!)
            specimenTests.groupBy { }
            val map = specimenTests.groupBy { it ->
                ServiceTestResultResponse().apply {
                    serviceId = it.serviceId
                    serviceCode = it.serviceCode
                    serviceName = it.serviceName
                }
            }
            dto.serviceTestResults = map.keys.map {
                it.serviceParameters = map[it]
                it
            }
            return dto
        }

        return dto
    }

    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmedResult(registerOrderNumber: String): TestResultDetailResponse {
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

    fun deliveredResult(registerOrderNumber: String): TestResultDetailResponse {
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

    fun updateTestParameter(
        param: TestParameterRequest,
    ): List<ServiceParameterTestResultResponse> {
        val testIds = param.testIds
        val serviceTestResults = clsServiceTestResultRepository.findAllByIdIn(testIds);
        serviceTestResults.forEach {
            it.status = param.status
        }
        return clsServiceTestResultRepository.findAllByTestId(testIds)
    }

}