package vn.vietlife.paraclinicalservice.lab.pathology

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
import vn.vietlife.paraclinicalservice.lab.entity.PathologyServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.PathologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterOrderExecutedEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterServiceExecutedEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime
import java.util.*

@Service
class PathologyServiceTestResultService(
    val pathologyServiceTestResultRepository: PathologyServiceTestResultRepository,
    val eventPublisher: ApplicationEventPublisher,
    val serviceResultHeaderService: LabServiceResultHeaderService,
    val specimenService: SpecimenService,
    val modelMapper: ModelMapper,
    val adminClient: AdminClient,
    val fileClient: FileClient,
    val requestUtils: RequestUtils,
) {
    @EventListener
    fun onPathologyServicePrescribedEvent(event: PathologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        prescribedServices.map {
            modelMapper.map(it, PathologyServiceTestResult::class.java).apply {
                resultHeaderId = it.resultHeaderId
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            pathologyServiceTestResultRepository.saveAll(it)
        }
    }

    fun findDetailByResultHeaderIdNumberAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): PathologyServiceTestResultResponse {

        val serviceResultHeader =
            serviceResultHeaderService.findById(resultHeaderId)
        val dto = modelMapper.map(serviceResultHeader, PathologyServiceTestResultResponse::class.java)
        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    PathologyAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl
                    }
                } ?: emptyList()
            }


        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen.sid
        dto.collectedAt = specimen.collectedAt

        val pathologyServiceTestResult =
            pathologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            ).orElseThrow {
                NotFoundException(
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
        resultHeaderId: UUID,
        serviceId: UUID,
        param: PathologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ) {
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
        val pathologyServiceTestResult =
            pathologyServiceTestResultRepository.findByResultHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            )
                .orElseThrow {
                    NotFoundException("serviceTestResult.notFound", "service result not found")
                }
        modelMapper.map(param, pathologyServiceTestResult)
    }


    @Transactional
    fun confirmResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceResultHeader = serviceResultHeaderService.findById(
            resultHeaderId
        )
        val serviceTestResult = pathologyServiceTestResultRepository.findAllByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!,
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

        if (serviceResultHeader.registerServiceId == null)
            eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        else
            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerServiceId!!))
    }


}