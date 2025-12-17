package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import jakarta.persistence.Id
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Transient
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.UUID

@Entity
@Table(schema = "system", name = "sys_storage_pharma")
@ErrorCode("SSP")
class StoragePharma(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null, //sys_storage.site_id
    var storageId: UUID? = null, //sys_storage.id
    var pharmaTypeId: UUID? = null, // sys_pharma.pharma_type
    var pharmaId: UUID? = null, //sys_pharma.id

    @Transient
    var pharmaCode: String? = null,
    @Transient
    var storageCode: String? = null,
) : BaseEntity()