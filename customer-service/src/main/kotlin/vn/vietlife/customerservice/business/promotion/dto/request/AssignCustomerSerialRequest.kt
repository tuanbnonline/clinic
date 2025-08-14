package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*

data class AssignCustomerSerialRequest(
    var serialId: UUID,
    var customerId: UUID,
)
