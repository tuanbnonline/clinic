package vn.vietlife.paraclinicalservice.business.dto.request

import java.time.LocalDateTime
import java.util.*

data class CreateOrUpdateParacliResultTemplateRequest(
    var name: String? = null,
    var serviceIds: List<UUID>? = null,
    var owner: UUID? = null,
    var isPublic: Boolean? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var note: String? = null,
)


class ParacliResultTemplateDetailProjection {
    var id: UUID? = null
    var code: String? = null
    var name: String? = null
    var services: String? = null
    var owner: String? = null
    var isPublic: Boolean? = null
    var description: String? = null
    var conclusion: String? = null
    var note: String? = null
    var isActive: Boolean? = null
    var attachments: List<ParacliResultTemplateAttachment>? = null
}

class ParacliResultTemplateAttachment {
    var fileName: String? = null
    var fileUrl: String? = null
}

/**
 * Search request for Paracli Result Template list screen.
 */
class ParacliResultTemplateSearchRequest {
    var name: String? = null
    var ownerId: UUID? = null //Required
    var serviceIds: List<UUID>? = listOf()
}


interface ParacliResultTemplateSearchProjection {
    fun getId(): UUID
    fun getCode(): String?
    fun getName(): String?
    fun getIsPublic(): Boolean?
    fun getOwner(): UUID?
    fun getOwnerName(): String?
    fun getServiceId(): UUID?
    fun getServiceNames(): String?
    fun getDescription(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): UUID?
    fun getCreatedByName(): String?
    fun getNote(): String?
    fun getIsActive(): Boolean?
}