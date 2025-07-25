package vn.vietlife.outpatientservice.business.cls.cytology

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsCytologyServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeader
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ClsPathologyServiceTestResult
import vn.vietlife.outpatientservice.business.event.CytologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException

@Service
class ClsCytologyServiceTestService(
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val clsCytologyServiceTestResultRepository: ClsCytologyServiceTestResultRepository,
    val modelMapper: ModelMapper
) {
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    fun onGynServicePrescribedEvent(event: CytologyPrescribedServiceEvent) {
        val clsServiceResultHeaders = event.prescribedServices.map {
            val serviceResultHeader = modelMapper.map(event, ClsServiceResultHeader::class.java)
            serviceResultHeader.apply {
                status = ClsServiceResultHeaderStatus.DRAFT
            }
        }

        clsServiceResultHeaderService.saveAll(clsServiceResultHeaders)

        val clsCytologyServiceTestResults = clsServiceResultHeaders.map {
            val pathologyServiceTestResult = modelMapper.map(event, ClsCytologyServiceTestResult::class.java)
            pathologyServiceTestResult.apply {
                serviceHeaderId = it.id
            }
        }

        clsCytologyServiceTestResultRepository.saveAll(clsCytologyServiceTestResults)
    }

    fun findDetailByRegisterOrderNumber(registerOrderNumber: String): ClsCytologyTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        val dto = modelMapper.map(serviceResultHeader, ClsCytologyTestResultResponse::class.java)
        val serviceTestGyn =
            clsCytologyServiceTestResultRepository.findDetailByServiceHeaderId(serviceResultHeader.id!!).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        modelMapper.map(serviceTestGyn, dto)
        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String,
        param: ClsCytologyTestResultRequest
    ): ClsCytologyTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        modelMapper.map(param, serviceResultHeader)
        val serviceTestGyn =
            clsCytologyServiceTestResultRepository.findDetailByServiceHeaderId(serviceResultHeader.id!!).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        modelMapper.map(param, serviceTestGyn)
        return findDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmResult(registerOrderNumber: String): ClsCytologyTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        return findDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String): ClsCytologyTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        return findDetailByRegisterOrderNumber(registerOrderNumber)
    }


}