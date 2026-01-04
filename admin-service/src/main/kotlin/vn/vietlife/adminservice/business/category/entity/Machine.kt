package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "MACHINE", name = "Máy xét nghiệm")
@Entity
@Table(schema = "system", name = "sys_machine")
class Machine(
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