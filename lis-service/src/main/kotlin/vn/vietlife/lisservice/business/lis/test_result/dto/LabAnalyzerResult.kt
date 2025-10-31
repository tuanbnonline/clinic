package vn.vietlife.lisservice.business.lis.test_result.dto

import java.time.LocalDate
import java.util.*

class LabAnalyzerResult(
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
)
