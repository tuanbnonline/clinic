package vn.vietlife.outpatientservice.business.lis.cytology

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
import vn.vietlife.outpatientservice.business.event.CytologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.lis.entity.CytologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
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
    private val adminClient: AdminClient,
    private val fileClient: FileClient
) {
    @EventListener
    fun onCytologyServicePrescribedEvent(event: CytologyPrescribedServiceEvent) {
        event.prescribedServices.map {
            modelMapper.map(it, CytologyServiceTestResult::class.java).apply {
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            cytologyServiceTestResultRepository.saveAll(it)
        }
    }


    fun findDetailByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): CytologyTestResultResponse {

        val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)

        val dto = modelMapper.map(serviceResultHeader, CytologyTestResultResponse::class.java)
        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    CytologyAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl

                    }
                } ?: emptyList()
            }

        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen.sid
        dto.collectedAt = specimen.collectedAt
        val serviceTestResult =
            cytologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
                .orElseThrow {
                    NotFoundException(
                        "service.notFound",
                        "service result header not found"
                    )
                }
        modelMapper.map(serviceTestResult, dto)

        dto.status = serviceResultHeader.status
        return dto
    }

    @Transactional
    fun save(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: CytologyTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ): CytologyTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findById(
            resultHeaderId
        )

        if (resultHeaderAttachFile != null && resultHeaderAttachFile.isNotEmpty()) {
            fileClient.uploadLocalMultipleFiles(
                resultHeaderAttachFile,
                serviceResultHeader.id!!,
                ObjectType.SERVICE_RESULT_HEADER
            )
        }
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
        return findDetailByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
    }

    @Transactional
    fun confirmResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)

        val serviceTestResult = cytologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        ).orElseThrow {
            NotFoundException("serviceTestResult.notFound", "service result not found")
        }
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED
    }

    @Transactional
    fun deliveryResult(resultHeaderId: UUID) {
        val serviceResultHeader = clsServiceResultHeaderService.findById(
            resultHeaderId
        )
        val allConfirmed = cytologyServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        if (serviceResultHeader.deptService == null)
            serviceResultHeader.deptService = requestUtils.getDepartmentId()
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()

        if (serviceResultHeader.registerServiceId == null)
            eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        else
            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerServiceId!!))
    }


}