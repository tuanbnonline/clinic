package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.entity.PharmaType
import vn.vietlife.adminservice.business.category.entity.StoragePharma
import java.util.*

data class StoragePharmaResponse(
    var id: UUID? = null,
    var siteId: UUID? = null, //sys_storage.site_id
    var storageId: UUID? = null, //sys_storage.id
    var pharmaTypeId: UUID? = null, // sys_pharma.pharma_type
    var pharmaId: UUID? = null, //sys_pharma.id
    var pharmaTypeName: String? = null,
    var pharmaName: String? = null,
    var pharmaCode: String? = null,
    var unitUseId: UUID? = null,
    var unitStorageId: UUID? = null,
) {
    constructor(sp: StoragePharma, p: Pharma?, pt: PharmaType?) : this(
        id = sp.id,
        siteId = sp.siteId,
        storageId = sp.storageId,
        pharmaTypeId = sp.pharmaTypeId,
        pharmaId = sp.pharmaId,
        pharmaTypeName = pt?.name,
        pharmaName = p?.name,
        pharmaCode = p?.code,
        unitUseId = p?.unitUseId,
        unitStorageId = p?.unitStorageId
    )
}

