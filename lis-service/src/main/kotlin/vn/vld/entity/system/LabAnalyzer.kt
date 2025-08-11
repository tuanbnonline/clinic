package vn.vld.entity.system

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "lis_lab_analyzer", schema = "system")
class LabAnalyzer(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var siteId: UUID? = null,

    var typeId: UUID? = null,

    var code: String? = null,

    var codeAccount: String? = null,

    var codeLis: String? = null,

    var name: String? = null,

    var isLease: Boolean = false,

    var purchaseDate: LocalDate? = null,

    var expireDate: LocalDate? = null,

    var installDate: LocalDate? = null,

    var manufacture: String? = null,

    var purchaseId: UUID? = null,

    var isActive: Boolean = true,

    var isDeleted: Boolean = false
) : BaseEntity()