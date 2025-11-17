package vn.vietlife.paraclinicalservice.lab.shared

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.event.RegisterOrderExecutedEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterServiceExecutedEvent
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.FileClient
import vn.vietlife.utils.payload.AttachmentResponse
import java.time.LocalDateTime
import java.util.*

abstract class AbstractServiceTestResultService(
    open val eventPublisher: ApplicationEventPublisher,
    open val labServiceResultHeaderService: LabServiceResultHeaderService,
    open val specimenService: SpecimenService,
    open val modelMapper: ModelMapper,
    open val fileClient: FileClient,
    open val requestUtils: RequestUtils,
) {
    val SERVICE_TEST_RESULT_NOT_FOUND = NotFoundException("serviceTestResult.notFound", "Không tìm thấy kết quả.")
    val SERVICE_TEST_RESULT_IS_ALL_CONFIRMED =
        OperationException("serviceTestResult.isAllConfirmed", "Kết quả chưa được xác nhận.")

    abstract fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID)
    abstract fun isAllConfirmed(resultHeaderId: UUID): Boolean


    fun getServiceResultHeaderByResultHeaderId(resultHeaderId: UUID): ServiceResultHeader {
        return labServiceResultHeaderService.findById(resultHeaderId)
    }

    fun uploadMultiFile(objectId: UUID, objectType: ObjectType, attachFiles: List<MultipartFile>?) {
        if (attachFiles?.isNotEmpty() == true) {
            fileClient.uploadLocalMultipleFiles(
                attachFiles,
                objectId,
                objectType
            ).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("uploadMultiFile.failed", "Quá trình upload file thất bại.")
            }
        }
    }

    //Cập nhật attachment bị xóa.
    fun saveMultiAttachment(objectId: UUID, objectType: ObjectType, attachmentIds: Set<UUID>?) {
        if (attachmentIds == null)
            return
        val cloudAttachmentIds = fileClient.getByObjectIdAndObjectType(objectId, objectType).run {
            if (status != HttpStatus.OK.value())
                throw OperationException("getByObjectIdAndObjectType.failed", "Lấy thông tin file đính kèm thất bại.")
            data?.map { it.id!! }?.toSet() ?: emptySet()
        }

        val deleteAttachmentIds = cloudAttachmentIds - attachmentIds

        deleteAttachmentIds.forEach { id ->
            fileClient.deleteById(id).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("deleteById.failed", "Quá trình xóa file thất bại.")
            }
        }
    }

    fun getAllAttachmentByObjectIdAndObjectType(objectId: UUID, objectType: ObjectType): List<AttachmentResponse> {
        return fileClient.getByObjectIdAndObjectType(objectId, objectType).run {
            if (status != HttpStatus.OK.value())
                throw OperationException("getByObjectIdAndObjectType.failed", "Lấy thông tin file đính kèm thất bại.")
            data?.map {
                AttachmentResponse().apply {
                    id = it.id
                    fileName = it.fileName
                    fileUrl = it.publicUrl
                }
            } ?: emptyList()
        }
    }

    fun copyMultiAttachment(srcAttachmentIds: Set<UUID>, dstObjectId: UUID, dstObjectType: ObjectType) {
        fileClient.copyLocalMultipleFiles(srcAttachmentIds, dstObjectId, dstObjectType).run {
            if (status != HttpStatus.OK.value())
                throw OperationException("copyMultiAttachment.failed", "Sao chép file kết quả mẫu thất bại.")
        }
    }

    fun getResultHeader(resultHeaderId: UUID): ResultHeaderResponse {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val dto = modelMapper.map(serviceResultHeader, ResultHeaderResponse::class.java)
        dto.resultHeaderId = resultHeaderId
        dto.resultHeaderStatus = serviceResultHeader.status
        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.collectedAt = specimen.collectedAt
        dto.sampleTypeName = specimenService.findSampleTypeNameByCategoryId(specimen.sampleType!!)
        dto.attachments = getAllAttachmentByObjectIdAndObjectType(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER)
        return dto
    }

    fun saveResultHeader(
        resultHeaderId: UUID,
        param: ResultHeaderRequest,
        attachFiles: List<MultipartFile>?
    ): ServiceResultHeader {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        modelMapper.map(param, serviceResultHeader)

        if (serviceResultHeader.deptService == null)
            serviceResultHeader.deptService = requestUtils.getDepartmentId()

        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_CONFIRMATION

        //1. Cần xử lý dong này trước, trường hợp khi xóa file củ , upfile mới
        saveMultiAttachment(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER, param.attachmentIds)
        //2.
        uploadMultiFile(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER, attachFiles)

        return serviceResultHeader
    }

    @Transactional
    open fun confirmResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT
        confirmServiceTestResult(resultHeaderId, serviceId)
    }

    @Transactional
    open fun deliveryResult(resultHeaderId: UUID) {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val allConfirmed = isAllConfirmed(resultHeaderId)
        if (!allConfirmed) {
            throw SERVICE_TEST_RESULT_IS_ALL_CONFIRMED
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()

        if (serviceResultHeader.registerServiceId == null)
            eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        else
            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerServiceId!!))
    }
}