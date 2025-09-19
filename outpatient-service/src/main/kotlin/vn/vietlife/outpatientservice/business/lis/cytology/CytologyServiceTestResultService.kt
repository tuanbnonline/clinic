package vn.vietlife.outpatientservice.business.lis.cytology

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
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.event.CytologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.lis.entity.CytologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.radiology.entity.RadiologyServiceResult
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDateTime
import java.util.*

@Service
class CytologyServiceTestResultService(
    val eventPublisher: ApplicationEventPublisher,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val lisSpecimenService: LabSpecimenService,
    val cytologyServiceTestResultRepository: CytologyServiceTestResultRepository,
    val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient
) {
    @EventListener
    fun onCytologyServicePrescribedEvent(event: CytologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        val prescribedServiceGroupMap = prescribedServices.groupBy { it.registerOrderId!! }

        //Luu y bao gom ca xet nghiem gui ngoai
        val serviceResultHeaders = prescribedServiceGroupMap.map { (registerOrderId, group) ->
            val prescribedService = group.first()
            ServiceResultHeader().apply {
                this@apply.registerOrderId = registerOrderId
                serviceGroupId = prescribedService.serviceGroupId
                registerOrderNumber = prescribedService.registerOrderNumber
                deptService = prescribedService.deptOrder
                status = ClsServiceResultHeaderStatus.DRAFT
            }
        }.let {
            clsServiceResultHeaderService.saveAll(it)
        }

        val serviceResultHeaderMap = serviceResultHeaders.associate { it.registerOrderId!! to it.id }

        prescribedServices.map {
            modelMapper.map(it, CytologyServiceTestResult::class.java).apply {
                resultHeaderId = serviceResultHeaderMap[it.registerOrderId]
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            cytologyServiceTestResultRepository.saveAll(it)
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

        if (serviceGroupCode != ServiceGroupCode.XNTBH.code)
            throw ValidationException(
                "registerOrderNumber.invalid",
                "registerOrderNumber not is ${ServiceGroupCode.XNTBH.code}"
            )
    }

    fun validationByServiceId(serviceId: UUID) {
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

    fun findDetailByRegisterOrderNumber(registerOrderNumber: String, serviceId: UUID): CytologyTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )

        val dto = modelMapper.map(serviceResultHeader, CytologyTestResultResponse::class.java)

        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen?.sid
        dto.collectedAt = specimen?.collectedAt
        val serviceTestResult =
            cytologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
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
        serviceId: UUID,
        param: CytologyTestResultRequest
    ): CytologyTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        modelMapper.map(param, serviceResultHeader)
        val cytologyServiceTestResult =
            cytologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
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
    fun confirmResult(registerOrderNumber: String, serviceId: UUID): CytologyTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceTestResult = cytologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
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
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val allConfirmed = cytologyServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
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