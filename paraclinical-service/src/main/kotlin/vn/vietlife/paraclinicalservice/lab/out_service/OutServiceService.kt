package vn.vietlife.paraclinicalservice.lab.out_service

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.history.HistoryTestResultRepository
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.OutpatientClient
import java.time.LocalDateTime
import java.util.*

@Service
class OutServiceService(
    private val historyTestResultRepository: HistoryTestResultRepository,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    specimenService: SpecimenService,
    eventPublisher: ApplicationEventPublisher,
    modelMapper: ModelMapper,
    requestUtils: RequestUtils,
    attachmentService: AttachmentService,
    outpatientClient: OutpatientClient
) : AbstractServiceTestResultService(
    eventPublisher,
    labServiceResultHeaderService,
    specimenService,
    modelMapper,
    attachmentService,
    outpatientClient,
    requestUtils
) {
    fun searchOutService(searchModel: OutServiceSearch, pageable: Pageable): Page<OutServiceSearchResponse> {
        return historyTestResultRepository.searchOutService(searchModel, pageable)
    }

    @Transactional
    fun sendOutService(resultHeaderId: UUID, param: SentOutServiceRequest) {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.TAKE_OUT
        serviceResultHeader.sentOutAt = LocalDateTime.now()
        modelMapper.map(param, serviceResultHeader)
//        eventPublisher.publishEvent(
//            RegisterOrderSendOutUpdatedEvent(
//                serviceResultHeader.registerOrderNumber!!,
//                param.deptSentOut!!,
//            )
//        )
    }

    @Transactional
    fun reportedOutService(
        resultHeaderId: UUID,
        param: ReportedOutServiceRequest,
        resultHeaderAttachFiles: List<MultipartFile>?
    ) {
        val serviceResultHeader= saveResultHeader(resultHeaderId,null,resultHeaderAttachFiles)
        modelMapper.map(param, serviceResultHeader)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT
    }

    @Transactional
    fun deliveryOutService(resultHeaderId: UUID, param: SignedOutServiceRequest, resultHeaderAttachFiles: List<MultipartFile>?) {
        val serviceResultHeader = deliveryResult(resultHeaderId)
        if (param.signedBy != null)
            serviceResultHeader.signedBy = param.signedBy
        serviceResultHeader.note = param.note
        //1. Cần xử lý dong này trước, trường hợp khi xóa file củ , upfile mới
        attachmentService.updateMultiAttachment(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER, param.attachmentIds)
        //2.
        attachmentService.uploadMultiAttachFile(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER, resultHeaderAttachFiles)
    }

    fun getDetailOutService(resultHeaderId: UUID): SendOutServiceDetailResponse {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val dto = modelMapper.map(serviceResultHeader, SendOutServiceDetailResponse::class.java)
        dto.attachments = attachmentService.getAllAttachmentByObjectIdAndObjectType(
            serviceResultHeader.id!!,
            ObjectType.SERVICE_RESULT_HEADER
        )
        return dto
    }


    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        throw OperationException("confirmServiceTestResult.notSupport", "confirmServiceTestResult.notSupport")
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return true
    }

    override fun getServiceTestResultByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): AbstractServiceTestResult {
        throw OperationException("method.notSupport","Không hổ trợ")
    }
}