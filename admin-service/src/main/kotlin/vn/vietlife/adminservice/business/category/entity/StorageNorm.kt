package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.business.category.dto.request.StorageNormData
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_storage_norm")
class StorageNorm(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var quantity: Int? = null,
    var quantityAlert: Int? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
    constructor(storageNorm: StorageNormData, storageId: Long? = null) : this(
        storageId = storageId,
        pharmaId = storageNorm.pharmaId,
        quantity = storageNorm.quantity,
        quantityAlert = storageNorm.quantityAlert,
    ) {
    }
}