package vn.vietlife.paraclinicalservice.lab.shared

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.RegisterOrderExecutedEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterServiceExecutedEvent
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDateTime
import java.util.*

abstract class AbstractServiceTestResultService(
    open val eventPublisher: ApplicationEventPublisher,
    open val labServiceResultHeaderService: LabServiceResultHeaderService,
    open val specimenService: SpecimenService,
    open val modelMapper: ModelMapper,
    open val attachmentService: AttachmentService,
    open val outpatientClient: OutpatientClient,
    open val requestUtils: RequestUtils,
) {
    val SERVICE_TEST_RESULT_NOT_FOUND = NotFoundException("serviceTestResult.notFound", "Không tìm thấy kết quả.")
    val SERVICE_TEST_RESULT_IS_ALL_CONFIRMED =
        OperationException("serviceTestResult.isAllConfirmed", "Kết quả chưa được xác nhận.")

    abstract fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID)

    abstract fun isAllConfirmed(resultHeaderId: UUID): Boolean

    //SERVICE TEST RESULT
    abstract fun getServiceTestResultByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): AbstractServiceTestResult

    //Service RESULT HEADER
    fun getServiceResultHeaderByResultHeaderId(resultHeaderId: UUID): ServiceResultHeader {
        return labServiceResultHeaderService.findById(resultHeaderId)
    }


    fun getResultHeader(resultHeaderId: UUID): ResultHeaderResponse {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val dto = modelMapper.map(serviceResultHeader, ResultHeaderResponse::class.java)
        dto.resultHeaderId = resultHeaderId
        dto.resultHeaderStatus = serviceResultHeader.status
        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.collectedAt = specimen.collectedAt
        dto.sampleTypeName = specimenService.findSampleTypeNameByCategoryId(specimen.sampleType!!)
        dto.attachments =
            attachmentService.getAllAttachmentByObjectIdAndObjectType(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER)
        return dto
    }

    fun saveResultHeader(
        resultHeaderId: UUID,
        param: ResultHeaderRequest?,
        attachFiles: List<MultipartFile>?
    ): ServiceResultHeader {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        if (param != null)
            modelMapper.map(param, serviceResultHeader)

        if (serviceResultHeader.deptService == null)
            serviceResultHeader.deptService = requestUtils.getDepartmentId()
        serviceResultHeader.reportedAt = LocalDateTime.now()
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_CONFIRMATION

        //1. Cần xử lý dong này trước, trường hợp khi xóa file củ , upfile mới
        attachmentService.updateMultiAttachment(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER, param?.attachmentIds)
        //2.
        attachmentService.uploadMultiAttachFile(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER, attachFiles)

        return serviceResultHeader
    }

    open fun cancelConfirmationServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceTestResult = getServiceTestResultByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
        serviceTestResult.status = ServiceResultTestStatus.DRAFT
    }

    //Hủy Xác Nhận
    @Transactional
    open fun cancelConfirmationResult(resultHeaderId: UUID, serviceId: UUID) {
        cancelConfirmationServiceTestResult(resultHeaderId, serviceId)
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_CONFIRMATION
    }


    @Transactional
    open fun confirmResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT
        confirmServiceTestResult(resultHeaderId, serviceId)
    }

    @Transactional
    open fun cancelResult(resultHeaderId: UUID) {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CANCEL
    }

    @Transactional
    open fun deliveryResult(resultHeaderId: UUID): ServiceResultHeader {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val allConfirmed = isAllConfirmed(resultHeaderId)
        if (!allConfirmed) {
            throw SERVICE_TEST_RESULT_IS_ALL_CONFIRMED
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()

        if (serviceResultHeader.registerServiceId == null)
            outpatientClient.updateRegisterOrderStatus(
                serviceResultHeader.registerOrderId!!,
                RegisterOrderStatus.EXECUTED
            )
        else
            outpatientClient.updateRegisterServiceStatus(
                serviceResultHeader.registerServiceId!!,
                RegisterServiceStatus.EXECUTED
            )
        return serviceResultHeader
    }
}