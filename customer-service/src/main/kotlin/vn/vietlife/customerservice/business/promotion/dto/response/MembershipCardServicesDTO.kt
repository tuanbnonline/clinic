package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices}
 */
data class MembershipCardServicesDTO(var id: Long? = null, var memcardId: Long? = null, var serviceId: Long? = null) :
    Serializable {
    constructor(c: MembershipCardServices) : this(
        id = c.id, memcardId = c.memcardId, serviceId = c.serviceId
    )
}