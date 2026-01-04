package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.util.*

@ResourceDef(code = "STORAGE_PHARMA_TYPE", name = "Loại dược kho")
@Entity
@Table(schema = "system", name = "sys_storage_pharma_type")
@EntityListeners(HasSiteIdEntityListener::class)
class StoragePharmaType(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
    var storageId: UUID? = null,
    var pharmaTypeId: UUID? = null,
) : BaseEntity(), HasSiteIdEntity