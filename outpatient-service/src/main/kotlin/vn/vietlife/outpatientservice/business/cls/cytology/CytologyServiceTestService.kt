package vn.vietlife.outpatientservice.business.cls.cytology

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.SpecimenService
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.outpatientservice.business.cls.ServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.CytologyServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.event.CytologyPrescribedServiceEvent
import vn.vietlife.utils.exception.OperationException
import java.time.LocalDateTime

@Service
class CytologyServiceTestService(
    val serviceResultHeaderService: ServiceResultHeaderService,
    val specimenService: SpecimenService,
    val cytologyServiceTestResultRepository: CytologyServiceTestResultRepository,
    val modelMapper: ModelMapper
) {
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    fun onCytologyServicePrescribedEvent(event: CytologyPrescribedServiceEvent) {
        event.prescribedServices.map {
            modelMapper.map(it, CytologyServiceTestResult::class.java).apply {
                status = ServiceResultTestStatus.DRAFT
            }
        }.also {
            cytologyServiceTestResultRepository.saveAll(it)
        }

    }

    fun findDetailByRegisterOrderNumber(registerOrderNumber: String, serviceId: Long): CytologyTestResultResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )


        val dto = modelMapper.map(serviceResultHeader, CytologyTestResultResponse::class.java)
        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen?.sid
        modelMapper.map(specimen, dto)
        val serviceTestResult =
            cytologyServiceTestResultRepository.findByServiceHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
                .orElseThrow {
                    NotFoundException(
                        "service.notFound",
                        "service result header not found"
                    )
                }
        modelMapper.map(serviceTestResult, dto)
        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String,
        serviceId: Long,
        param: CytologyTestResultRequest
    ): CytologyTestResultResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        modelMapper.map(param, serviceResultHeader)
        val cytologyServiceTestResult =
            cytologyServiceTestResultRepository.findByServiceHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
                .orElseThrow {
                    NotFoundException(
                        "service.notFound",
                        "service result header not found"
                    )
                }
        modelMapper.map(param, cytologyServiceTestResult)
        return findDetailByRegisterOrderNumber(registerOrderNumber, serviceId)
    }

    @Transactional
    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmResult(registerOrderNumber: String, serviceId: Long): CytologyTestResultResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceTestResult = cytologyServiceTestResultRepository.findByServiceHeaderIdAndServiceId(
            serviceResultHeader.id!!,
            serviceId
        ).orElseThrow {
            NotFoundException("serviceTestResult.notFound", "service result not found")
        }
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        return findDetailByRegisterOrderNumber(registerOrderNumber, serviceId)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String): CytologyTestResultResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        val allConfirmed = cytologyServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedAt = LocalDateTime.now()
        return CytologyTestResultResponse()
    }


}