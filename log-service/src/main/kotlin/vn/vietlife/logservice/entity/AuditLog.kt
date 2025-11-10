package vn.vietlife.logservice.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(schema = "log", name = "audit_log")
class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
    @Column(length = 32)
    var methodHash: String? = null
    var timestamp: Instant? = null
    var serviceName: String? = null
    var traceId: UUID? = null
    var userId: UUID? = null
    var siteId: UUID? = null
    var metadata: String? = null
    var source: String? = null
    var resource: String? = null

    @Column(columnDefinition = "jsonb")
    var request: String? = null

    @Column(columnDefinition = "jsonb")
    var response: String? = null
    var errorMessage: String? = null
    var startTime: Long? = null
    var endTime: Long? = null
}