package vn.vietlife.pharmaservice.business.pharmaStandard.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@ResourceDef(code = "PHARMA_STANDARD", name = "Định mức vật tư tiêu hao")
@Entity
@Table(schema = "hms", name = "storage_pharma_standard")
@ErrorCode("SPS")
class StoragePharmaStandard(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storageId: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    @Type(value = ScopeEnumType::class)
    @Column(columnDefinition = "hms.scope")
    var scope: Scope? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()