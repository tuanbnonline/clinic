package vn.vld.entity.system

import jakarta.persistence.*
import org.hibernate.annotations.Immutable
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate

@Entity
@Table(name = "sys_lis_lab_analyzer", schema = "system")
class LabAnalyzer(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var siteId: Long? = null,

    var typeId: Long? = null,

    var code: String? = null,

    var codeAccount: String? = null,

    var codeLis: String? = null,

    var name: String? = null,

    var isLease: Boolean = false,

    var purchaseDate: LocalDate? = null,

    var expireDate: LocalDate? = null,

    var installDate: LocalDate? = null,

    var manufacture: String? = null,

    var purchaseId: Long? = null,

    var isActive: Boolean = true,

    var isDeleted: Boolean = false
) : BaseEntity()