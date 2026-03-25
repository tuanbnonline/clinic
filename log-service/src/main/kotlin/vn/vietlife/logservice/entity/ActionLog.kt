package vn.vietlife.logservice.entity

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import vn.vietlife.utils.abac.ResourceDef
import java.time.Instant
import java.util.*

@Entity
@Table(schema = "log", name = "action_log")
@ResourceDef(code = "ACTION_LOG", name = "Nhật ký thao tác")
class ActionLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(length = 32)
    var methodHash: String? = null
    var timestamp: Instant? = null

    @Column(length = 100)
    var serviceName: String? = null
    var traceId: UUID? = null
    var userId: UUID? = null
    var siteId: UUID? = null

    @Column(length = 5000)
    var metadata: String? = null

    @Column(length = 2000)
    var source: String? = null

    @Column(length = 1000)
    var resource: String? = null

    @Column(length = 100)
    var action: String? = null

    @Column(length = 45)
    var ipAddress: String? = null
    var status: Int? = null

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var request: String? = null

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var response: String? = null

    @Column(length = 5000)
    var errorMessage: String? = null
    var startTime: Long? = null
    var endTime: Long? = null
}
