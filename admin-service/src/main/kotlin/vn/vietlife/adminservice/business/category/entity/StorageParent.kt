package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener

@Entity
@Table(name = "sys_storage_parent")
@EntityListeners(HasSiteIdEntityListener::class)
class StorageParent(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    override var siteId: Long? = null,
    var storageChildId: Long? = null,
    var storageParentId: Long? = null,
) : BaseEntity(), HasSiteIdEntity