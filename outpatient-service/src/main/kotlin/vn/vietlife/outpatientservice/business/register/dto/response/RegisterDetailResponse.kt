package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.MoreInfo
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.Primary
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity

data class RegisterDetailResponse(
    val id: Long? = null,
    var primary: Primary? = null,
    var moreInfo: MoreInfo? = null,

    var promotions: MutableList<RegisterPolicyEntity> = mutableListOf(),
    var vouchers: MutableList<RegisterPolicyEntity> = mutableListOf(),
    var memberCards: MutableList<RegisterPolicyEntity> = mutableListOf(),
    var combos: MutableList<RegisterPolicyEntity> = mutableListOf(),
)
