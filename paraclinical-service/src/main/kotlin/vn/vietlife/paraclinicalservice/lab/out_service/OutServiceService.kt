package vn.vietlife.paraclinicalservice.lab.out_service

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.history.HistoryTestResultRepository
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.shared.ResultCancelReasonRepository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.OutpatientClient
import java.time.LocalDateTime
import java.util.*

@Service
class OutServiceService(
    private val historyTestResultRepository: HistoryTestResultRepository,
    resultCancelReasonRepository: ResultCancelReasonRepository,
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
    requestUtils,
    resultCancelReasonRepository
) {
    fun searchOutService(searchModel: OutServiceSearch, pageable: Pageable): Page<OutServiceSearchResponse> {
        return historyTestResultRepository.searchOutService(searchModel, pageable)
    }


    @Transactional
    fun sendOutRegisterOrder(registerOrderId: UUID, param: SentOutServiceRequest) {
        labServiceResultHeaderService.findAllByRegisterOrderId(registerOrderId).forEach {
            it.status = ClsServiceResultHeaderStatus.RECEIVED
            it.isSentOut = true
            modelMapper.map(param, it)
        }
        outpatientClient.updateRegisterOrderSendOut(registerOrderId).run {
            if (status != HttpStatus.OK.value())
                throw OperationException("sendOutRegisterOrder.failed", "Gửi ngoài phiếu thất bại.")
        }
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
        val serviceResultHeader = saveResultHeader(resultHeaderId, null, resultHeaderAttachFiles)
        modelMapper.map(param, serviceResultHeader)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT
    }

    @Transactional
    fun deliveryOutService(
        resultHeaderId: UUID,
        param: SignedOutServiceRequest,
        resultHeaderAttachFiles: List<MultipartFile>?
    ) {
        val serviceResultHeader = releaseResult(resultHeaderId)
        if (param.signedBy != null)
            serviceResultHeader.signedBy = param.signedBy
        serviceResultHeader.note = param.note
        //1. Cần xử lý dong này trước, trường hợp khi xóa file củ , upfile mới
        attachmentService.updateMultiAttachment(resultHeaderId, ObjectType.SERVICE_RESULT_HEADER, param.attachmentIds)
        //2.
        attachmentService.uploadMultiAttachFile(
            resultHeaderId,
            ObjectType.SERVICE_RESULT_HEADER,
            resultHeaderAttachFiles
        )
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
        throw OperationException("confirmServiceTestResult.notSupport", "Không hỗ trợ xác nhận kết quả xét nghiệm")
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return true
    }

    override fun getServiceTestResultByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): AbstractServiceTestResult {
        throw OperationException("method.notSupport", "Không hổ trợ")
    }

    @Transactional
    fun splitSendOutService(param: SplitSendOutServiceRequest): SendOutServiceDetailResponse {
        val splitRegisterServices = param.splitRegisterServices!!
        val registerServiceIds = splitRegisterServices.map { it.registerServiceId!! }
        val newRegisterOrder = outpatientClient.splitRegisterOrder(registerServiceIds).run {
            if (this.status != HttpStatus.OK.value())
                throw OperationException("splitRegisterOrder.failed", "Không thể tách phiếu chỉ định")
            else
                data!!
        }
        if (param.splitRegisterServices?.size == 1) {
            val first = param.splitRegisterServices!!.first()
            if (first.separatePrint!!) {
                var serviceResultHeader = labServiceResultHeaderService.findByRegisterOrderIdAndRegisterServiceId(
                    first.registerOrderId!!,
                    first.registerServiceId!!
                )
                serviceResultHeader.apply {
                    registerOrderId = newRegisterOrder.id
                    registerOrderNumber = newRegisterOrder.registerOrderNumber
                    isSentOut = true
                }
                sendOutService(serviceResultHeader.id!!, param)
                serviceResultHeader = getServiceResultHeaderByResultHeaderId(serviceResultHeader.id!!)
                return modelMapper.map(serviceResultHeader, SendOutServiceDetailResponse::class.java)
            }
        }

        val srh = ServiceResultHeader().apply {
            serviceGroupId = newRegisterOrder.serviceGroupId
            registerOrderId = newRegisterOrder.id
            registerOrderNumber = newRegisterOrder.registerOrderNumber
            if (param.splitRegisterServices?.size == 1)
                registerServiceId = registerServiceIds.first()
            status = ClsServiceResultHeaderStatus.PROCESSING
            deptService = newRegisterOrder.deptService
            isSentOut = true
        }
        var serviceResultHeader = labServiceResultHeaderService.createServiceResultHeader(srh, ServiceType.XN)
        sendOutService(serviceResultHeader.id!!, param)
        serviceResultHeader = getServiceResultHeaderByResultHeaderId(serviceResultHeader.id!!)
        return modelMapper.map(serviceResultHeader, SendOutServiceDetailResponse::class.java)
    }
}