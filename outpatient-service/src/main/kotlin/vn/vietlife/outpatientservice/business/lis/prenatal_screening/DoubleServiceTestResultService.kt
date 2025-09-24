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
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.event.DoublePrescribedServiceEvent
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.RiskTestResult
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.DoubleServiceTestResult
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
class DoubleServiceTestResultService(
    val eventPublisher: ApplicationEventPublisher,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val lisSpecimenService: LabSpecimenService,
    val doubleServiceTestResultRepository: DoubleServiceTestResultRepository,
    val riskTestResultRepository: RiskTestResultRepository,
    val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient,
    private val fileClient: FileClient
) {
    @EventListener
    fun onDoubleServicePrescribedEvent(event: DoublePrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices

        prescribedServices.map {
            modelMapper.map(it, DoubleServiceTestResult::class.java).apply {
                resultHeaderId = it.resultHeaderId
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            doubleServiceTestResultRepository.saveAll(it)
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

        if (serviceGroupCode != ServiceGroupCode.XNDT.code)
            throw ValidationException(
                "resultHeaderId.invalid",
                "resultHeaderId not is ${ServiceGroupCode.XNDT.code}"
            )
    }

    fun validationByServiceId(serviceId: UUID) {
        val serviceGroupCode = adminClient.getServiceByIdDetail(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid",
                "Service.invalid"
            )
        }
        if (serviceGroupCode != ServiceGroupCode.XNDT.code)
            throw ValidationException(
                "Service is ${ServiceGroupCode.XNDT.code}",
                "Service is ${ServiceGroupCode.XNDT.code}"
            )
    }

    fun findDetailByResultHeaderId(resultHeaderId: UUID, serviceId: UUID): DoubleTestResultResponse {

        val serviceResultHeader = clsServiceResultHeaderService.findById(
            resultHeaderId
        )

        val dto = modelMapper.map(serviceResultHeader, DoubleTestResultResponse::class.java)
        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    DoubleAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl
                    }
                } ?: emptyList()
            }

        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen.sid
        dto.collectedAt = specimen.collectedAt
        val serviceTestResult =
            doubleServiceTestResultRepository.findByResultHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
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
        param: DoubleTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ) {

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
            doubleServiceTestResultRepository.findByResultHeaderIdAndServiceId(serviceResultHeader.id!!, serviceId)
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

        val serviceTestResult = doubleServiceTestResultRepository.findByResultHeaderIdAndServiceId(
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
        val allConfirmed = doubleServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        if (serviceResultHeader.deptService == null)
            serviceResultHeader.deptService = requestUtils.getDepartmentId()
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()

        //Cap nhat hai bang RegisterOrder va RegisterService la da thuc hien ket dich hoan thanh
        if (serviceResultHeader.registerServiceId == null)
            eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        else
            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerServiceId!!))
    }


}
