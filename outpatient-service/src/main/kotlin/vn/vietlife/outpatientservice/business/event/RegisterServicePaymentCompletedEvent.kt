package vn.vietlife.outpatientservice.business.event

import java.util.UUID

class RegisterServicePaymentCompletedEvent(
    val registerServiceIds: List<UUID>
)
