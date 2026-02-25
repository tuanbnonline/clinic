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
import kotlin.collections.component1
import kotlin.collections.component2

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

    //Gửi ngoài nguyên phiếu, man hinh tiep nhan mau
    @Transactional
    fun sendOutRegisterOrder(registerOrderId: UUID, param: SentOutServiceRequest) {
        val prescribedServices = outpatientClient.getAllPrescribedServiceByRegisterOrderId(registerOrderId).run {
            if (status != HttpStatus.OK.value()) throw OperationException(
                "outpatientClient.getAllPrescribedServiceByRegisterOrderId",
                "Có lỗi lấy thông tin dịch vụ thực hiện"
            ) else
                data
        }

        val prescribedServiceGroupBy = prescribedServices?.groupBy { it.separatePrint!! }
        prescribedServiceGroupBy?.map { (separatePrint, group) ->
            val resultHeaders = if (separatePrint)
                group.map {
                    modelMapper.map(it, ServiceResultHeader::class.java)
                }
            else {
                //In CHUNG 1 phiếu kết quả -> khi chỉ định đã tạo phiếu phiếu chỉ định theo service_group_id & is_out_service
                group.groupBy { it.registerOrderId!! }.map { (registerOrderId, group) ->
                    val prescribedService = group.first()
                    modelMapper.map(prescribedService, ServiceResultHeader::class.java).apply {
                        registerServiceId = null
                    }
                }
            }
            resultHeaders.forEach { resultHeader ->
                resultHeader.apply {
                    code = serviceResultHeaderService.generateCode(
                        ServiceType.XN.name
                    )
                    status = ClsServiceResultHeaderStatus.PROCESSING
                    sentBy = param.sentBy
                    sentOutFrom = param.sentOutFrom
                    sentOutTo = param.sentOutTo
                    noteSentOut = param.noteSentOut
                    isSentOut = true
                }
            }
            resultHeaders
        }?.flatMap { it }?.takeIf { it.isNotEmpty() }
            ?.let {
                serviceResultHeaderService.saveAllLab(it)
            }

        serviceResultHeaderService.findAllByRegisterOrderId(registerOrderId).forEach {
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
    fun splitSendOutService(param: SplitSendOutServiceRequest) {
        //Task #1047
        //kiem tra RH1 da ton tai
        val splitRegisterServices = param.splitRegisterServices!!
        val registerOrderId = splitRegisterServices.first().registerOrderId!!
        if (serviceResultHeaderService.findAllByRegisterOrderId(registerOrderId)
                .isNotEmpty()
        ) {
            val prescribedServices = outpatientClient.getAllPrescribedServiceByRegisterOrderId(registerOrderId).run {
                if (status != HttpStatus.OK.value()) throw OperationException(
                    "outpatientClient.getAllPrescribedServiceByRegisterOrderId",
                    "Có lỗi lấy thông tin dịch vụ thực hiện"
                ) else
                    data
            }

            val prescribedServiceGroupBy = prescribedServices?.groupBy { it.separatePrint!! }
            prescribedServiceGroupBy?.map { (separatePrint, group) ->
                val resultHeaders = if (separatePrint)
                    group.map {
                        modelMapper.map(it, ServiceResultHeader::class.java)
                    }
                else {
                    //In CHUNG 1 phiếu kết quả -> khi chỉ định đã tạo phiếu phiếu chỉ định theo service_group_id & is_out_service
                    group.groupBy { it.registerOrderId!! }.map { (registerOrderId, group) ->
                        val prescribedService = group.first()
                        modelMapper.map(prescribedService, ServiceResultHeader::class.java).apply {
                            registerServiceId = null
                        }
                    }
                }
                resultHeaders.forEach { resultHeader ->
                    resultHeader.apply {
                        code = serviceResultHeaderService.generateCode(
                            ServiceType.XN.name
                        )
                        status = ClsServiceResultHeaderStatus.PROCESSING
                    }
                }
                resultHeaders
            }?.flatMap { it }?.takeIf { it.isNotEmpty() }
                ?.let {
                    serviceResultHeaderService.saveAllLab(it)
                }
        }

        val registerServiceIds = splitRegisterServices.map { it.registerServiceId!! }
        val newRegisterOrder = outpatientClient.splitRegisterOrder(registerServiceIds).run {
            if (this.status != HttpStatus.OK.value())
                throw OperationException("splitRegisterOrder.failed", "Có lỗi tách phiếu chỉ định")
            else
                data!!
        }


        val prescribedServiceGroupBy = splitRegisterServices.groupBy { it.separatePrint!! }
        prescribedServiceGroupBy.map { (separatePrint, group) ->
            val resultHeaders = if (separatePrint)
            //In rieng
                group.map {
                    modelMapper.map(it, ServiceResultHeader::class.java)
                }
            else {
                //In CHUNG 1 phiếu kết quả -> khi chỉ định đã tạo phiếu phiếu chỉ định theo service_group_id & is_out_service
                group.groupBy { it.registerOrderId!! }.map { (registerOrderId, group) ->
                    val prescribedService = group.first()
                    modelMapper.map(prescribedService, ServiceResultHeader::class.java).apply {
                        registerServiceId = null
                    }
                }
            }
            resultHeaders.forEach { resultHeader ->
                resultHeader.apply {
                    this.registerOrderId = newRegisterOrder.id
                    this.registerOrderNumber = newRegisterOrder.registerOrderNumber
                    code = serviceResultHeaderService.generateCode(
                        ServiceType.XN.name
                    )
                    status = ClsServiceResultHeaderStatus.TAKE_OUT
                    sentBy = param.sentBy
                    sentOutFrom = param.sentOutFrom
                    sentOutTo = param.sentOutTo
                    noteSentOut = param.noteSentOut
                    isSentOut = true
                }
            }
            resultHeaders
        }.flatMap { it }.takeIf { it.isNotEmpty() }
            ?.let {
                serviceResultHeaderService.saveAllLab(it)
            }
    }
}