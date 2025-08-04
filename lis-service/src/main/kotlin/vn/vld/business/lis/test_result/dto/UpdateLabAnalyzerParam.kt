package vn.vld.business.lis.test_result.dto

import java.time.LocalDate

data class UpdateLabAnalyzerParam (
    var id: Long,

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

    var purchaseId: Long? = null
)
