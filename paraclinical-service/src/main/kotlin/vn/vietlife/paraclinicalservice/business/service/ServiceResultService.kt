package vn.vietlife.paraclinicalservice.business.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRequest
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultResponse
import java.util.*

@Service
class ServiceResultService(
    private val serviceResultHeaderService: ServiceResultHeaderService,
    private val serviceResultFunctionTestService: ServiceResultFunctionTestService

) {

    @Transactional
    fun save(
        serviceTypeCode: String,
        registerServiceId: UUID,
        param: ServiceResultRequest?,
        attachFiles: List<MultipartFile>?
    ): ServiceResultResponse {
        try {
            val serviceResultRes = ServiceResultResponse()
            println(param)
//        val serviceResultHeader = ServiceResultHeader().apply {
//            serviceGroupId =
//        }
//
//
//        var filePaths = mutableListOf<String>()
//
//        try {
//            val tableName = ServiceResultAttachment::class.java.getAnnotation(Table::class.java)?.name
//            attachFiles?.forEach { item ->
//                var serviceResultAttachment = ServiceResultAttachment()
//                serviceResultAttachment = clsServiceResultAttachmentRepository.save(serviceResultAttachment)
//                val objectFile = fileClient.uploadAndSave(
//                    file = item,
//                    objectId = serviceResultAttachment.id!!,
//                    objectType = tableName!!,
//                    storageType = StorageType.LOCAL,
//                    channel = ServiceType.CDHA.code
//                )
//                serviceResultAttachment.apply {
//                    filePath = objectFile.storagePath
//                    this.resultHeaderId = resultHeaderId
//                    fileExtension = FilenameUtils.getExtension(item.originalFilename)
//                    orderDetailId = serviceResult.registerServiceId
//                }
//                filePaths.add(serviceResultAttachment.filePath!!)
//            }
//
//
//            if (param == null)
//                return findDTOByRadiologyServiceResultId(serviceResultId)
//
//            modelMapper.map(param, serviceResult)
//
//            val serviceResultHeader = clsServiceResultHeaderService.findById(resultHeaderId)
//            modelMapper.map(param, serviceResultHeader)
//            serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
//            serviceResultHeader.signedBy = param.signedBy ?: requestUtils.getUserId()
//            serviceResultHeader.signedAt = LocalDateTime.now()
//            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerOrderId!!))
//
//
//            val allConfirmed =
//                clsServiceResultHeaderService.findAllByRegisterOrderId(serviceResultHeader.registerOrderId!!)
//                    .all { it.status == ClsServiceResultHeaderStatus.COMPLETE }
//            if (allConfirmed)
//                eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))


            return serviceResultRes

        } catch (throwable: Throwable) {
//            fileService.deleteFiles(filePaths)
            throw throwable
        }
    }
}