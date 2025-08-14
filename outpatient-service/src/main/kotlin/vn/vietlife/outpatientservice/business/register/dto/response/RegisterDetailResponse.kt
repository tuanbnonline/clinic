package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.MoreInfo
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.Primary
import java.util.*

data class RegisterDetailResponse(
    val id: UUID? = null,
    var primary: Primary? = null,
    var moreInfo: MoreInfo? = null,

    var promotions: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var vouchers: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var memberCards: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var combos: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var pricePolicies: MutableList<RegisterPolicyProjection> = mutableListOf(),

    var canUpdateRegisterService: Boolean? = false,
)
