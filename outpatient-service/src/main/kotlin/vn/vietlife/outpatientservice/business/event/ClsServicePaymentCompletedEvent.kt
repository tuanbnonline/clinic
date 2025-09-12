package vn.vietlife.outpatientservice.business.event

import java.util.UUID

class ClsServicePaymentCompletedEvent(
    val registerServiceIds: List<UUID>
)
