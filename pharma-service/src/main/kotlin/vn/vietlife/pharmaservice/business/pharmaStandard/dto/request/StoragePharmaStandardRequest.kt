package vn.vietlife.pharmaservice.business.pharmaStandard.dto.request

import jakarta.validation.Valid
import vn.vietlife.core.constant.Scope
import java.util.*

data class StoragePharmaStandardRequest(
    @Valid
    var general: StoragePharmaStandardGeneralRequest? = null,
    @Valid
    var details: MutableList<StoragePharmaStandardDetailRequest> = mutableListOf(),

    )

data class StoragePharmaStandardGeneralRequest(
    var name: String? = null,
    var code: String? = null,
    var scope: Scope? = null,
    var storageId: UUID? = null,
    var isActive: Boolean? = true,
    var note: String? = null,
)

data class StoragePharmaStandardDetailRequest(
    var id: UUID? = null,
    var pharmaId: UUID? = null,
    var quantity: Double? = null,
    var unitId: UUID? = null,
    var note: String? = null,
)

