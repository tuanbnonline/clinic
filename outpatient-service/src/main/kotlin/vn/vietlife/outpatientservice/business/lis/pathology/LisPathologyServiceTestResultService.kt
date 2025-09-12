package vn.vietlife.outpatientservice.business.lis.pathology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.event.PathologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.lis.entity.PathologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDateTime
import java.util.*

@Service
class LisPathologyServiceTestResultService(
    val lisSpecimenService: LabSpecimenService,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val lisPathologyServiceTestResultRepository: LisPathologyServiceTestResultRepository,
    val modelMapper: ModelMapper,
    private val adminClient: AdminClient,
    val eventPublisher: ApplicationEventPublisher,
    val requestUtils: RequestUtils
) {
    @EventListener
    fun onPathologyServicePrescribedEvent(event: PathologyPrescribedServiceEvent) {
        event.prescribedServices.map {
            modelMapper.map(it, PathologyServiceTestResult::class.java).apply {
                status = ServiceResultTestStatus.DRAFT
            }
        }.also {
            lisPathologyServiceTestResultRepository.saveAll(it)
        }
    }

    fun validationByRegisterOrderNumber(registerOrderNumber: String) {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) data!!.code else throw ValidationException(
                "ServiceGroup.registerOrderNumber.invalid",
                "ServiceGroup.registerOrderNumber.invalid"
            )
        }

        if (serviceGroupCode != ServiceGroupCode.XNGPB.code)
            throw ValidationException(
                "registerOrderNumber.invalid",
                "registerOrderNumber not is ${ServiceGroupCode.XNGPB.code}"
            )
    }

    fun validationByServiceId(serviceId: UUID) {
        val serviceGroupCode = adminClient.getServiceByIdDetail(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid",
                "Service.invalid"
            )
        }
        if (serviceGroupCode != ServiceGroupCode.XNGPB.code)
            throw ValidationException(
                "Service is ${ServiceGroupCode.XNGPB.code}",
                "Service is ${ServiceGroupCode.XNGPB.code}"
            )
    }

    fun findDetailByRegisterOrderNumberAndServiceId(
        registerOrderNumber: String,
        serviceId: UUID
    ): LisPathologyServiceTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)

        val serviceResultHeader =
            clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        val dto = modelMapper.map(serviceResultHeader, LisPathologyServiceTestResultResponse::class.java)

        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen?.sid
        modelMapper.map(specimen, dto)

        val serviceTestResult =
            lisPathologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            ).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceTestResult.notFound",
                    "serviceTestResult not found"
                )
            }
        modelMapper.map(serviceTestResult, dto)
        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String,
        serviceId: UUID,
        param: LisPathologyServiceTestResultRequest
    ): LisPathologyServiceTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        modelMapper.map(param, serviceResultHeader)
        val serviceTestResult =
            lisPathologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            )
                .orElseThrow {
                    NotFoundException("serviceTestResult.notFound", "service result not found")
                }
        modelMapper.map(param, serviceTestResult)
        return findDetailByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
    }

    @Transactional
    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmResult(registerOrderNumber: String, serviceId: UUID): LisPathologyServiceTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED
        val serviceTestResult = lisPathologyServiceTestResultRepository.findAllByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!,
            serviceId
        ).orElseThrow {
            NotFoundException("serviceTestResult.notFound", "service result not found")
        }
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM

        return findDetailByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String) {
        validationByRegisterOrderNumber(registerOrderNumber)

        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val allConfirmed = lisPathologyServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedBy = requestUtils.getUserId()
        serviceResultHeader.signedAt = LocalDateTime.now()
        eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerOrderId!!))
    }


}