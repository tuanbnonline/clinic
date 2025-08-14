package vn.vietlife.outpatientservice.business.radiology

import jakarta.persistence.Table
import jakarta.transaction.Transactional
import org.apache.commons.io.FilenameUtils
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.StorageType
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultAttachmentRepository
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultAttachment
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.event.RadiologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyCompleteSearch
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyCompleteSearchResponse
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyServiceResultRequest
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyServiceResultResponse
import vn.vietlife.outpatientservice.business.radiology.entity.RadiologyServiceResult
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime

@Service
class RadiologyServiceResultService(
    val eventPublisher: ApplicationEventPublisher,
    private val requestUtils: RequestUtils,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val clsServiceResultAttachmentRepository: ClsServiceResultAttachmentRepository,
    val radiologyServiceResultRepository: RadiologyServiceResultRepository,
    val radiologyServiceResultJDBCTemplate: RadiologyServiceResultJDBCTemplate,
    val adminClient: AdminClient,
    val fileClient: FileClient,
    val modelMapper: ModelMapper,
) {
    @EventListener
    fun onRadiologyPrescribedServiceEvent(event: RadiologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        prescribedServices.forEach {
            var serviceResultHeader = modelMapper.map(it, ServiceResultHeader::class.java).apply {
                status = ClsServiceResultHeaderStatus.DRAFT
            }

            serviceResultHeader = clsServiceResultHeaderService.save(serviceResultHeader)

            val serviceResult = RadiologyServiceResult().apply {
                resultHeaderId = serviceResultHeader.id
                registerServiceId = it.registerServiceId
            }
            radiologyServiceResultRepository.save(serviceResult)
        }
    }

    fun findDTOByRadiologyServiceResultId(serviceResultId: Long): RadiologyServiceResultResponse {
        val dto = radiologyServiceResultJDBCTemplate.findDTOByServiceResultId(serviceResultId).orElseThrow {
            NotFoundException("serviceResultId.notFound", "serviceResultId.notFound")
        }

        dto.fileUrls = clsServiceResultAttachmentRepository.findAllByResultHeaderId(dto.resultHeaderId!!)
            .map { it ->
                "http://172.16.0.89:8888/file-service/api/v1/file?path=${it.filePath}"
            }
        dto.signedBy = dto.signedBy ?: requestUtils.getUserId()
        return dto
    }

    @Transactional
    fun save(
        serviceResultId: Long,
        param: RadiologyServiceResultRequest?,
        attachFiles: List<MultipartFile>?
    ): RadiologyServiceResultResponse {
        val serviceResult = radiologyServiceResultRepository.findById(serviceResultId)
            .orElseThrow { NotFoundException("RadiologyServiceResult.notFound", "RadiologyServiceResult.notFound") }


        val resultHeaderId = serviceResult.resultHeaderId!!
        var filePaths = mutableListOf<String>()

        try {
            val tableName = ServiceResultAttachment::class.java.getAnnotation(Table::class.java)?.name
            attachFiles?.forEach { item ->
                var serviceResultAttachment = ServiceResultAttachment()
                serviceResultAttachment = clsServiceResultAttachmentRepository.save(serviceResultAttachment)
                val objectFile = fileClient.uploadAndSave(
                    file = item,
                    objectId = serviceResultAttachment.id!!,
                    objectType = tableName!!,
                    storageType = StorageType.LOCAL,
                    channel = ServiceType.CDHA.code
                )
                serviceResultAttachment.apply {
                    filePath = objectFile.storagePath
                    this.resultHeaderId = resultHeaderId
                    fileExtension = FilenameUtils.getExtension(item.originalFilename)
                    orderDetailId = serviceResult.registerServiceId
                }
                filePaths.add(serviceResultAttachment.filePath!!)
            }


            if (param == null)
                return findDTOByRadiologyServiceResultId(serviceResultId)

            modelMapper.map(param, serviceResult)

            val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)
            modelMapper.map(param, serviceResultHeader)
            serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
            serviceResultHeader.signedBy = param.signedBy ?: requestUtils.getUserId()
            serviceResultHeader.signedAt = LocalDateTime.now()
            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerOrderId!!))


            val allConfirmed =
                clsServiceResultHeaderService.findAllByRegisterOrderId(serviceResultHeader.registerOrderId!!)
                    .all { it.status == ClsServiceResultHeaderStatus.COMPLETE }
            if (allConfirmed)
                eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))


            return findDTOByRadiologyServiceResultId(serviceResultId)

        } catch (throwable: Throwable) {
//            fileService.deleteFiles(filePaths)
            throw throwable
        }
    }

    fun searchComplete(
        serviceTypeCode: String,
        searchModel: RadiologyCompleteSearch,
        pageable: Pageable
    ): Page<RadiologyCompleteSearchResponse> {
        val page = radiologyServiceResultRepository.searchComplete(
            serviceTypeCode,
            ClsServiceResultHeaderStatus.COMPLETE.name,
            searchModel,
            pageable
        )
        val content = page.content.map { item ->
            modelMapper.map(item, RadiologyCompleteSearchResponse::class.java).apply {
                fileUrls = clsServiceResultAttachmentRepository.findAllByResultHeaderId(resultHeaderId!!)
                    .map { it ->
                        "http://172.16.0.89:8888/file-service/api/v1/file?path=${it.filePath}"
                    }
            }
        }
        return PageImpl(content, page.pageable, page.totalElements)
    }

    @Transactional
    fun confirm(serviceResultId: Long) {
        val serviceResult = radiologyServiceResultRepository.findById(serviceResultId)
            .orElseThrow { NotFoundException("RadiologyServiceResult.notFound", "RadiologyServiceResult.notFound") }
        val serviceResultHeader = clsServiceResultHeaderService.findById(serviceResult.resultHeaderId!!)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PROCESSING
    }

}