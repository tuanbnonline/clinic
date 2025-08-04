package vn.vietlife.outpatientservice.business.lis.cytology

import org.modelmapper.ModelMapper
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.outpatientservice.business.lis.LisSpecimenService
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.outpatientservice.business.lis.LisServiceResultHeaderService
import vn.vietlife.outpatientservice.business.lis.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.lis.entity.CytologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.event.CytologyPrescribedServiceEvent
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDateTime

@Service
class CytologyServiceTestResultService(
    val lisServiceResultHeaderService: LisServiceResultHeaderService,
    val lisSpecimenService: LisSpecimenService,
    val cytologyServiceTestResultRepository: CytologyServiceTestResultRepository,
    val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient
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

    fun validationByRegisterOrderNumber(registerOrderNumber: String) {
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) data!!.code else throw ValidationException(
                "ServiceGroup.registerOrderNumber.invalid",
                "ServiceGroup.registerOrderNumber.invalid"
            )
        }

        if (serviceGroupCode != ServiceGroupCode.XNTBH.code)
            throw ValidationException(
                "registerOrderNumber.invalid",
                "registerOrderNumber not is ${ServiceGroupCode.XNTBH.code}"
            )
    }

    fun validationByServiceId(serviceId: Long) {
        val serviceGroupCode = adminClient.getServiceByIdDetail(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid",
                "Service.invalid"
            )
        }
        if (serviceGroupCode != ServiceGroupCode.XNTBH.code)
            throw ValidationException(
                "Service is ${ServiceGroupCode.XNTBH.code}",
                "Service is ${ServiceGroupCode.XNTBH.code}"
            )
    }

    fun findDetailByRegisterOrderNumber(registerOrderNumber: String, serviceId: Long): CytologyTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )


        val dto = modelMapper.map(serviceResultHeader, CytologyTestResultResponse::class.java)
        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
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
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(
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
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(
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
    fun deliveryResult(registerOrderNumber: String) {
        validationByRegisterOrderNumber(registerOrderNumber)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        val allConfirmed = cytologyServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedBy = requestUtils.getUserId()
        serviceResultHeader.signedAt = LocalDateTime.now()
    }


}