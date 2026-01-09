package vn.vietlife.utils.feign.dto.request.outpatient


data class RegisterPoliciesRequestDTO(
    var promotions: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var vouchers: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var memberCards: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var combos: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var pricePolicies: MutableList<RegisterPolicyRequest> = mutableListOf(),
)