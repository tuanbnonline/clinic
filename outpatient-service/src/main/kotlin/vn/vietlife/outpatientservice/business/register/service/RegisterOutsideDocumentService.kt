package vn.vietlife.outpatientservice.business.register.service

import org.modelmapper.ModelMapper
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterOutsideDocumentItem
import vn.vietlife.outpatientservice.business.register.entity.RegisterOutsideDocumentEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterOutsideDocumentRepository
import vn.vietlife.utils.feign.common.FileClient
import java.util.*

@Service
class RegisterOutsideDocumentService(
    private val registerOutsideDocumentRepository: RegisterOutsideDocumentRepository,
    private val fileClient: FileClient,
    private val modelMapper: ModelMapper,

    ) {

    fun save(registerOutsideDocument: RegisterOutsideDocumentEntity): RegisterOutsideDocumentEntity {
        return registerOutsideDocumentRepository.save(registerOutsideDocument)
    }

    fun save(
        item: RegisterOutsideDocumentItem,
        registerId: UUID,
    ): RegisterOutsideDocumentEntity {
        val registerOutsideDocumentEntity = RegisterOutsideDocumentEntity(
            registerId = registerId,
            outsideDocument = item.outsideDocument,
        )
        save(registerOutsideDocumentEntity)

        if (item.attachments.isNotEmpty()) {
            fileClient.uploadLocalMultipleFiles(
                files = item.attachments,
                objectId = registerOutsideDocumentEntity.id!!,
                objectType = ObjectType.REGISTER_OUTSIDE_DOCUMENT,
            )
        }
        return registerOutsideDocumentEntity
    }

    fun save(request: RegisterOutsideDocumentItem): RegisterOutsideDocumentEntity {
        return save(request, request.registerId!!)

    }

    fun delete(id: UUID) {
        fileClient.deleteByObjectIdAndObjectType(id, ObjectType.REGISTER_OUTSIDE_DOCUMENT)
        return registerOutsideDocumentRepository.deleteById(id)
    }

    fun getByRegisterId(registerId: UUID): MutableList<RegisterOutsideDocumentItem> {
        val items = registerOutsideDocumentRepository.findAllByRegisterId(registerId)
        return items.mapTo(mutableListOf()) { item ->
            val mapped = modelMapper.map(item, RegisterOutsideDocumentItem::class.java)
            val response = fileClient.getByObjectIdAndObjectType(
                item.id!!,
                ObjectType.REGISTER_OUTSIDE_DOCUMENT
            )
            mapped.attachmentResponses =
                if (response.status == HttpStatus.OK.value()) {
                    response.data?.toMutableList() ?: mutableListOf()
                } else mutableListOf()

            mapped
        }


    }
}
