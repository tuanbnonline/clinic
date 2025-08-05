package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener

@Entity
@Table(name = "sys_storage_pharma_type")
@EntityListeners(HasSiteIdEntityListener::class)
class StoragePharmaType(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    override var siteId: Long? = null,
    var storageId: Long? = null,
    var pharmaTypeId: Long? = null,
) : BaseEntity(), HasSiteIdEntity