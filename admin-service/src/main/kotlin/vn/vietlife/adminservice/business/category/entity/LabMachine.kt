package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "sys_lab_machine")
class LabMachine(
    var siteId: UUID? = null,

    var typeId: UUID? = null,

    var groupId: UUID? = null,

    var codeAccount: String? = null,

    var codeLis: String? = null,

    var isLease: Boolean = false,

    var purchaseDate: LocalDate? = null,

    var expireDate: LocalDate? = null,

    var installDate: LocalDate? = null,

    var manufacture: String? = null,

    var purchaseId: UUID? = null,
) : ACategory(), ICategoryCanDelete