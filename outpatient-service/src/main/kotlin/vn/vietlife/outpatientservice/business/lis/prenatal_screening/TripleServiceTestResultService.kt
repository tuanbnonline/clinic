package vn.vietlife.outpatientservice.business.lis.prenatal_screening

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
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.event.TriplePrescribedServiceEvent
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.RiskTestResult
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.TripleServiceTestResult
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
class TripleServiceTestResultService(
    val eventPublisher: ApplicationEventPublisher,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val lisSpecimenService: LabSpecimenService,
    val tripleServiceTestResultRepository: TripleServiceTestResultRepository,
    val riskTestResultRepository: RiskTestResultRepository,
    val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient,
    private val fileClient: FileClient
) {
    @EventListener
    fun onTripleServicePrescribedEvent(event: TriplePrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices

        prescribedServices.map {
            modelMapper.map(it, TripleServiceTestResult::class.java).apply {
                resultHeaderId = it.resultHeaderId
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            tripleServiceTestResultRepository.saveAll(it)
        }
    }

    fun validationByRegisterOrderNumber(resultHeaderId: UUID) {
        val serviceResultHeader = clsServiceResultHeaderService.findById(
            resultHeaderId
        )
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) data!!.code else throw ValidationException(
                "ServiceGroup.resultHeaderId.invalid",
                "ServiceGroup.resultHeaderId.invalid"
            )
        }

        if (serviceGroupCode != ServiceGroupCode.XNTT.code)
            throw ValidationException(
                "resultHeaderId.invalid",
                "resultHeaderId not is ${ServiceGroupCode.XNTT.code}"
            )
    }

    fun validationByServiceId(serviceId: UUID) {
        val serviceGroupCode = adminClient.getServiceByIdDetail(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid",
                "Service.invalid"
            )
        }
        if (serviceGroupCode != ServiceGroupCode.XNTT.code)
            throw ValidationException(
                "Service is ${ServiceGroupCode.XNTT.code}",
                "Service is ${ServiceGroupCode.XNTT.code}"
            )
    }

    fun findDetailByRegisterOrderNumber(resultHeaderId: UUID, serviceId: UUID): TripleTestResultResponse {
        validationByRegisterOrderNumber(resultHeaderId)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findById(
            resultHeaderId
        )

        val dto = modelMapper.map(serviceResultHeader, TripleTestResultResponse::class.java)
        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    TripleAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl
                    }
                } ?: emptyList()
            }

        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen.sid
        dto.collectedAt = specimen.collectedAt
        val serviceTestResult =
            tripleServiceTestResultRepository.findByResultHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
                .orElseThrow {
                    NotFoundException(
                        "service.notFound",
                        "service result header not found"
                    )
                }
        modelMapper.map(serviceTestResult, dto)
        dto.risks = riskTestResultRepository.findAllByTripleDoubleTestId(serviceTestResult.id!!).map {
            modelMapper.map(it, RiskTestResultItem::class.java)
        }

        dto.status = serviceResultHeader.status
        return dto
    }

    @Transactional
    fun save(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: TripleTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ) {
        validationByRegisterOrderNumber(resultHeaderId)
        validationByServiceId(serviceId)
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
        val serviceTestResult =
            tripleServiceTestResultRepository.findByResultHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
                .orElseThrow {
                    NotFoundException(
                        "service.notFound",
                        "service result header not found"
                    )
                }
        modelMapper.map(param, serviceTestResult)
        riskTestResultRepository.softDeleteAllByTripleDoubleTestId(serviceTestResult.id!!)
        param.risks?.forEach {
            it.tripleDoubleTestId = serviceTestResult.id
        }
        param.risks?.map { modelMapper.map(it, RiskTestResult::class.java) }
            ?.takeIf { it.isNotEmpty() }
            ?.let {
                riskTestResultRepository.saveAll(it)
            }
    }

    @Transactional
    fun confirmResult(resultHeaderId: UUID, serviceId: UUID) {
        validationByRegisterOrderNumber(resultHeaderId)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findById(
            resultHeaderId
        )

        val serviceTestResult = tripleServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!,
            serviceId
        ).orElseThrow {
            NotFoundException("serviceTestResult.notFound", "service result not found")
        }
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED
    }

    @Transactional
    fun deliveryResult(resultHeaderId: UUID) {
        validationByRegisterOrderNumber(resultHeaderId)
        val serviceResultHeader = clsServiceResultHeaderService.findById(
            resultHeaderId
        )
        val allConfirmed = tripleServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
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