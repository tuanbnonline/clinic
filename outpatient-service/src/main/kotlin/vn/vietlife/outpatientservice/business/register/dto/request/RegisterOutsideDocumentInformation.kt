package vn.vietlife.outpatientservice.business.register.dto.request

import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDateTime
import java.util.*


data class RegisterOutsideDocumentInformation(
//    var deleteIds: List<UUID> = emptyList(),
    var items: MutableList<RegisterOutsideDocumentItem> = mutableListOf(),
    var registerId: UUID,
)

data class RegisterOutsideDocumentItem(
    var id: UUID? = null,
    var outsideDocument: UUID? = null,
    var outsideDocumentName: String? = null,
    var attachments: MutableList<MultipartFile> = mutableListOf(),
    var attachmentResponses: MutableList<AttachmentFeignResponse> = mutableListOf(),
    var createdAt: LocalDateTime? = null,
    @field:NotNull
    var registerId: UUID? = null,
)