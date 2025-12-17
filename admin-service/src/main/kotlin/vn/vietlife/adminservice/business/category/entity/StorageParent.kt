package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.util.*

@Entity
@Table(schema = "system", name = "sys_storage_parent")
@EntityListeners(HasSiteIdEntityListener::class)
class StorageParent(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
    var storageChildId: UUID? = null,
    var storageParentId: UUID? = null,
) : BaseEntity(), HasSiteIdEntity