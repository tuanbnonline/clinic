package vn.vietlife.paraclinicalservice.lab.event

import java.util.UUID

class RegisterServiceExecutingEvent(
    val registerServiceIds: List<UUID>
)

class RegisterServiceExecutedEvent(
    val registerServiceId: UUID
)
