package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.entity.StorageNorm

data class StorageNormResponse(
    var id: Long? = null,
    var storageId: Long? = null,
    var storageName: String? = null,
    var pharmaId: Long? = null,
    var pharmaName: String? = null,
    var quantity: Int? = null,
    var quantityAlert: Int? = null,
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,
) {
    constructor(sn: StorageNorm, s: Storage, p: Pharma) : this(
        id = sn.id,
        storageId = sn.storageId,
        storageName = s.name,
        pharmaId = sn.pharmaId,
        pharmaName = p.name,
        quantity = sn.quantity,
        quantityAlert = sn.quantityAlert,
        isActive = sn.isActive,
        isDeleted = sn.isDeleted,
    )
}
