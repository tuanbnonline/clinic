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
import vn.vietlife.paraclinicalservice.business.dto.request.ParacliResultTemplateAttachment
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
    fun findDetailByResultTemplateCode(resultTemplateCode: String): ParacliResultTemplateDetailProjection {
        val dto = paracliResultTemplateJDBCTemplate.findDetailByCode(resultTemplateCode)
            .orElseThrow { NotFoundException("notFound", "Không tìm thấy mẫu kết quả") }
        dto.attachments = fileClient.getByObjectIdAndObjectType(dto.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
            data?.map {
                ParacliResultTemplateAttachment().apply {
                    fileName = it.fileName
                    fileUrl = it.publicUrl
                }
            } ?: emptyList()
        }

        return dto
    }

    fun findById(id: UUID): ParacliResultTemplate =
        paracliResultTemplateRepository.findById(id)
            .orElseThrow { NotFoundException("notFound", "Không tìm thấy mẫu kết quả") }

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
        attachFile(entity.id!!, attachFiles)
        saveDetails(entity.id!!, param.serviceIds!!)
        paracliResultTemplateRepository.flush()
        return findDetailByResultTemplateCode(entity.code!!)
    }

    fun attachFile(objectId: UUID, attachFiles: List<MultipartFile>?) {
        if (attachFiles?.isNotEmpty() == true)
            fileClient.uploadLocalMultipleFiles(attachFiles, objectId, ObjectType.PARACLI_RESULT_TEMPLATE)
    }

    fun saveDetails(paracliResultTemplateId: UUID, serviceIds: List<UUID>) {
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
        attachFile(entity.id!!, attachFiles)
        paracliResultTemplateDetailRepository.softDeleteByParacliResultTemplateId(entity.id!!)
        saveDetails(entity.id!!, param.serviceIds!!)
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

