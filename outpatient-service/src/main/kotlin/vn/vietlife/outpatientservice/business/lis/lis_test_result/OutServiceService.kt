package vn.vietlife.outpatientservice.business.lis.lis_test_result

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderSendOutUpdatedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.*
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime
import java.util.UUID

@Service
class OutServiceService(
    private val lisTestResultRepository: LisTestResultRepository,
    private val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    private val eventPublisher: ApplicationEventPublisher,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val i18n: I18n,
    private val fileClient: FileClient
) {
    fun searchOutService(searchModel: OutServiceSearch, pageable: Pageable): Page<OutServiceSearchResponse> {
        return lisTestResultRepository.searchOutService(searchModel, pageable)
    }

    @Transactional
    fun sendOutService(resultHeaderId: UUID, param: SentOutServiceRequest) {
        val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.TAKE_OUT
        serviceResultHeader.sentOutAt = LocalDateTime.now()
        modelMapper.map(param, serviceResultHeader)
        eventPublisher.publishEvent(
            RegisterOrderSendOutUpdatedEvent(
                serviceResultHeader.registerOrderNumber!!,
                param.deptSentOut!!,
                param.sentOutBy!!
            )
        )
    }

    @Transactional
    fun reportedOutService(
        resultHeaderId: UUID,
        param: ReportedOutServiceRequest,
        attachFiles: List<MultipartFile>?
    ) {
        val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)
        modelMapper.map(param, serviceResultHeader)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.TAKE_IN
        serviceResultHeader.reportedAt = LocalDateTime.now()
        if (attachFiles?.isNotEmpty() == true)
            fileClient.uploadLocalMultipleFiles(attachFiles, serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER)
    }

    @Transactional
    fun deliveryOutService(resultHeaderId: UUID) {
        val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()

        if (serviceResultHeader.registerServiceId == null)
            eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        else
            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerServiceId!!))
    }

    fun getDetailOutService(resultHeaderId: UUID): SendOutServiceDetailResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)
        val dto = modelMapper.map(serviceResultHeader, SendOutServiceDetailResponse::class.java)
        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    SendOutAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl
                    }
                } ?: emptyList()
            }
        return dto
    }
}