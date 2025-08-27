package vn.vietlife.utils.feign.dto.response

import java.time.LocalDate
import java.util.UUID

class MachineFeignResponse {
    var id: UUID? = null
    var code: String? = null
    var name: String? = null
    var siteId: UUID? = null

    var typeId: UUID? = null

    var groupId: UUID? = null

    var codeAccount: String? = null

    var codeLis: String? = null

    var isLease: Boolean = false

    var purchaseDate: LocalDate? = null

    var expireDate: LocalDate? = null

    var installDate: LocalDate? = null

    var manufacture: String? = null

    var purchaseId: UUID? = null
}
