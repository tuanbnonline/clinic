package vn.vietlife.paraclinicalservice.lab.cytology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.entity.CytologyServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.CytologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime
import java.util.*
import vn.vietlife.paraclinicalservice.lab.event.RegisterServiceExecutedEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterOrderExecutedEvent

@Service
class CytologyServiceTestResultService(
    val eventPublisher: ApplicationEventPublisher,
    val serviceResultHeaderService: LabServiceResultHeaderService,
    val specimenService: SpecimenService,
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

        val serviceResultHeader = serviceResultHeaderService.findById(resultHeaderId)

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

        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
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
        val serviceResultHeader = serviceResultHeaderService.findById(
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
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_CONFIRMATION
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
        val serviceResultHeader = serviceResultHeaderService.findById(resultHeaderId)

        val serviceTestResult = cytologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        ).orElseThrow {
            NotFoundException("serviceTestResult.notFound", "service result not found")
        }
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT
    }

    @Transactional
    fun deliveryResult(resultHeaderId: UUID) {
        val serviceResultHeader = serviceResultHeaderService.findById(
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