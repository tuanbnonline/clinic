package vn.vietlife.pharmaservice.business.pharmaStandard.dto.response

import vn.vietlife.core.constant.Scope
import java.util.*

data class StoragePharmaStandardResponse(
    var general: StoragePharmaStandardGeneralResponse = StoragePharmaStandardGeneralResponse(),
    var details: List<StoragePharmaStandardDetailResponse> = emptyList(),
)

data class StoragePharmaStandardGeneralResponse(
    var name: String? = null,
    var code: String? = null,
    var scope: Scope? = null,
    var storageId: UUID? = null,
    var isActive: Boolean? = true,
    var note: String? = null,
)

interface StoragePharmaStandardDetailResponse {
    fun getId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getQuantity(): Double?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getNote(): String?
}

