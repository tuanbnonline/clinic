package vn.vietlife.customerservice.business.appointment.dto.request

data class RegisterPoliciesRequestDTO(
    var promotions: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var vouchers: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var memberCards: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var combos: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var pricePolicies: MutableList<RegisterPolicyRequest> = mutableListOf(),
)