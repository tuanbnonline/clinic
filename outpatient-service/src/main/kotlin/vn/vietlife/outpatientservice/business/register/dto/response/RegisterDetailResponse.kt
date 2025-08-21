package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.MoreInfo
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.Primary
import java.util.*
import vn.vietlife.outpatientservice.business.register.dto.request.AdditionalInformation
import vn.vietlife.outpatientservice.business.register.dto.request.AdministrativeInformation
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterInformation
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterServiceInformation


data class RegisterDetailResponse(
    val id: UUID? = null,
    var administrativeInfo: AdministrativeInformation = AdministrativeInformation(),

    var additionalInfo: AdditionalInformation = AdditionalInformation(),

//    var relativeInfo: RelativeInformation = RelativeInformation(),

    var registerInfo: RegisterInformation = RegisterInformation(),

    var registerServiceInfo: RegisterServiceInformation = RegisterServiceInformation(),

    var registerPoliciesInfo: RegisterPoliciesResponseInformation = RegisterPoliciesResponseInformation(),

    var canUpdateRegisterService: Boolean? = false,
)

data class RegisterPoliciesResponseInformation(
    var promotions: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var vouchers: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var memberCards: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var combos: MutableList<RegisterPolicyProjection> = mutableListOf(),
    var pricePolicies: MutableList<RegisterPolicyProjection> = mutableListOf(),
)