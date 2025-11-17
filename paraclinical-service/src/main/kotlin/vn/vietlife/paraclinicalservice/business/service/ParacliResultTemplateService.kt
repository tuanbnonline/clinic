package vn.vietlife.paraclinicalservice.business.service

import jakarta.persistence.Table
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.paraclinicalservice.business.dto.request.CreateOrUpdateParacliResultTemplateRequest
import vn.vietlife.paraclinicalservice.business.dto.request.ParacliResultTemplateDetailProjection
import vn.vietlife.paraclinicalservice.business.dto.request.ParacliResultTemplateSearchRequest
import vn.vietlife.paraclinicalservice.business.entity.ParacliResultTemplate
import vn.vietlife.paraclinicalservice.business.entity.ParacliResultTemplateDetail
import vn.vietlife.paraclinicalservice.business.repository.ParacliResultTemplateDetailRepository
import vn.vietlife.paraclinicalservice.business.repository.ParacliResultTemplateJDBCTemplate
import vn.vietlife.paraclinicalservice.business.repository.ParacliResultTemplateRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.FileClient
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.payload.AttachmentResponse
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*


@Service
class ParacliResultTemplateService(
    val paracliResultTemplateRepository: ParacliResultTemplateRepository,
    val paracliResultTemplateJDBCTemplate: ParacliResultTemplateJDBCTemplate,
    val paracliResultTemplateDetailRepository: ParacliResultTemplateDetailRepository,
    val jpaUtils: JpaUtils,
    val modelMapper: ModelMapper,
    private val fileClient: FileClient,
    private val requestUtils: RequestUtils,
) {
    val CODE_PREFIX = "KQM"

    fun findById(id: UUID): ParacliResultTemplate {
        return paracliResultTemplateRepository.findById(id)
            .orElseThrow { NotFoundException("paracliResultTemplate.notFound", "Không tìm thấy mẫu kết quả") }
    }

    fun findDetailByResultTemplateCode(resultTemplateCode: String): ParacliResultTemplateDetailProjection {
        val dto = paracliResultTemplateJDBCTemplate.findDetailByCode(resultTemplateCode)
            .orElseThrow { NotFoundException("notFound", "Không tìm thấy mẫu kết quả") }
        dto.attachments = getAllAttachmentByObjectIdAndObjectType(dto.id!!, ObjectType.PARACLI_RESULT_TEMPLATE)
        return dto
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

    fun getDetailById(id: UUID): ParacliResultTemplateDetailProjection {
        val resultTemplate = findById(id)
        return modelMapper.map(resultTemplate, ParacliResultTemplateDetailProjection::class.java).apply {
            attachments = getAllAttachmentByObjectIdAndObjectType(id, ObjectType.PARACLI_RESULT_TEMPLATE)
        }
    }


    fun search(request: ParacliResultTemplateSearchRequest, pageable: Pageable) =
        paracliResultTemplateRepository.search(request, pageable)

    fun getNextCode(): String {
        val clazz = ParacliResultTemplate::class.java
        val tableName = clazz.getAnnotation(Table::class.java)?.name!!
        val current = jpaUtils.increaseSeqByTableName(tableName)
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        return "${CODE_PREFIX}.$date.${current.toString().padStart(3, '0')}"
    }

    @Transactional
    fun create(
        param: CreateOrUpdateParacliResultTemplateRequest,
        attachFiles: List<MultipartFile>?
    ): ParacliResultTemplateDetailProjection {
        val entity = modelMapper.map(param, ParacliResultTemplate::class.java)
        entity.code = getNextCode()
        paracliResultTemplateRepository.save(entity)

        uploadMultiFile(entity.id!!, attachFiles)

        saveResultTemplateDetails(entity.id!!, param.serviceIds!!)
        paracliResultTemplateRepository.flush()

        return findDetailByResultTemplateCode(entity.code!!)
    }

    fun uploadMultiFile(objectId: UUID, attachFiles: List<MultipartFile>?) {
        if (attachFiles?.isNotEmpty() == true)
            fileClient.uploadLocalMultipleFiles(attachFiles, objectId, ObjectType.PARACLI_RESULT_TEMPLATE)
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

    fun saveResultTemplateDetails(paracliResultTemplateId: UUID, serviceIds: List<UUID>) {
        val detailEntities = serviceIds.map {
            ParacliResultTemplateDetail(
                paracliResultTemplateId = paracliResultTemplateId,
                serviceId = it
            )
        }
        paracliResultTemplateDetailRepository.saveAllAndFlush(detailEntities)
    }

    @Transactional
    fun update(
        id: UUID,
        param: CreateOrUpdateParacliResultTemplateRequest,
        attachFiles: List<MultipartFile>?
    ): ParacliResultTemplateDetailProjection {
        var entity = findById(id)
        //1. Cần xử lý dong này trước, trường hợp khi xóa file củ , upfile mới
        saveMultiAttachment(id, ObjectType.PARACLI_RESULT_TEMPLATE, param.attachmentIds)

        //2.
        uploadMultiFile(entity.id!!, attachFiles)

        paracliResultTemplateDetailRepository.softDeleteByParacliResultTemplateId(entity.id!!)
        saveResultTemplateDetails(entity.id!!, param.serviceIds!!)

        modelMapper.map(param, entity)
        entity = paracliResultTemplateRepository.saveAndFlush(entity)
        return findDetailByResultTemplateCode(entity.code!!)
    }

    @Transactional
    fun delete(id: UUID) {
        fileClient.deleteByObjectIdAndObjectType(id, ObjectType.PARACLI_RESULT_TEMPLATE).run {
            if (this.status != HttpStatus.OK.value()) throw OperationException(
                "deleteFileFailed",
                "Không thể xóa file đính kèm"
            )
        }
        paracliResultTemplateRepository.softDeleteById(id)
    }

    fun findAllByServiceId(serviceId: UUID): List<ParacliResultTemplate> {
        val employeeId = requestUtils.getEmployeeId()
        val lstResultTemplate = paracliResultTemplateRepository.findAllByServiceId(serviceId, employeeId)
        return lstResultTemplate
    }
}

