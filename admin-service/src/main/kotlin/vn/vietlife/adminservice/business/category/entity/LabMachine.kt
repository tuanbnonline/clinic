package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDate

@Entity
@Table(name = "sys_lab_machine")
class LabMachine(

    var siteId: Long? = null,

    var typeId: Long? = null,

    var groupId: Long? = null,

    var codeAccount: String? = null,

    var codeLis: String? = null,

    var isLease: Boolean = false,

    var purchaseDate: LocalDate? = null,

    var expireDate: LocalDate? = null,

    var installDate: LocalDate? = null,

    var manufacture: String? = null,

    var purchaseId: Long? = null,
) : ACategory(), ICategoryCanDelete