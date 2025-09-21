package vn.vietlife.outpatientservice.business.lis.pathology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.event.PathologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.lis.entity.PathologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime
import java.util.*

@Service
class PathologyServiceTestResultService(
    val labSpecimenService: LabSpecimenService,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val pathologyServiceTestResultRepository: PathologyServiceTestResultRepository,
    val modelMapper: ModelMapper,
    private val adminClient: AdminClient,
    val eventPublisher: ApplicationEventPublisher,
    val requestUtils: RequestUtils,
    private val fileClient: FileClient
) {
    @EventListener
    fun onPathologyServicePrescribedEvent(event: PathologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        val prescribedServiceGroupMap = prescribedServices.groupBy { it.registerOrderId!! }

        //Luu y bao gom ca xet nghiem gui ngoai
        val serviceResultHeaders = prescribedServiceGroupMap.map { (registerOrderId, group) ->
            val prescribedService = group.first()
            ServiceResultHeader().apply {
                this@apply.registerOrderId = registerOrderId
                serviceGroupId = prescribedService.serviceGroupId
                registerOrderNumber = prescribedService.registerOrderNumber
                deptService = prescribedService.deptService
                status = ClsServiceResultHeaderStatus.DRAFT
            }
        }.let {
            clsServiceResultHeaderService.saveAll(it)
        }

        val serviceResultHeaderMap = serviceResultHeaders.associate { it.registerOrderId!! to it.id }

        prescribedServices.map {
            modelMapper.map(it, PathologyServiceTestResult::class.java).apply {
                resultHeaderId = serviceResultHeaderMap[it.registerOrderId]
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            pathologyServiceTestResultRepository.saveAll(it)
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
    ): PathologyServiceTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)

        val serviceResultHeader =
            clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        val dto = modelMapper.map(serviceResultHeader, PathologyServiceTestResultResponse::class.java)
        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    PathologyAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl =
                            "http://localhost:8888/file-service/api/v1/public/file/download/path/${it.storagePath}"
                    }
                } ?: emptyList()
            }


        val specimen = labSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen.sid
        dto.collectedAt = specimen.collectedAt

        val pathologyServiceTestResult =
            pathologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            ).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "serviceTestResult.notFound",
                    "serviceTestResult not found"
                )
            }
        modelMapper.map(pathologyServiceTestResult, dto)

        dto.status = serviceResultHeader.status
        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String,
        serviceId: UUID,
        param: PathologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ): PathologyServiceTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        if (resultHeaderAttachFile != null && resultHeaderAttachFile.isNotEmpty()) {
            fileClient.uploadLocalMultipleFiles(
                resultHeaderAttachFile,
                serviceResultHeader.id!!,
                ObjectType.SERVICE_RESULT_HEADER
            )
        }
        modelMapper.map(param, serviceResultHeader)
        val pathologyServiceTestResult =
            pathologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            )
                .orElseThrow {
                    NotFoundException("serviceTestResult.notFound", "service result not found")
                }
        modelMapper.map(param, pathologyServiceTestResult)
        return findDetailByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
    }



    @Transactional
    fun confirmResult(registerOrderNumber: String, serviceId: UUID) {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED
        val serviceTestResult = pathologyServiceTestResultRepository.findAllByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!,
            serviceId
        ).orElseThrow {
            NotFoundException("serviceTestResult.notFound", "service result not found")
        }
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String) {
        validationByRegisterOrderNumber(registerOrderNumber)

        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val allConfirmed = pathologyServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        if (serviceResultHeader.deptService == null)
            serviceResultHeader.deptService = requestUtils.getDepartmentId()
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()
        eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerOrderId!!))
    }


}