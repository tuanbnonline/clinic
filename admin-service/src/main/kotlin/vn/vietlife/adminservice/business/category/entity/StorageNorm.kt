package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.business.category.dto.request.StorageNormData
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "STORAGE_NORM", name = "Định mức kho")
@Entity
@Table(schema = "system", name = "sys_storage_norm")
class StorageNorm(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var quantity: Int? = null,
    var quantityAlert: Int? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
    constructor(storageNorm: StorageNormData, storageId: UUID? = null) : this(
        storageId = storageId,
        pharmaId = storageNorm.pharmaId,
        quantity = storageNorm.quantity,
        quantityAlert = storageNorm.quantityAlert,
    )
}