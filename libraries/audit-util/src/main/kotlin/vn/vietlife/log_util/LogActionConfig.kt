package vn.vietlife.log_util

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "log", name = "log_action_config")
class LogActionConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(length = 32)
    var methodHash: String? = null    //md5Hash
    var serviceName: String? = null
    var mvcTierName: String? = null
    var methodName: String? = null
    var path: String? = null
    var httpMethod: String? = null

    @Column(columnDefinition = "TEXT")
    var methodGenericString: String? = null

    //Set= true khi muốn trace log method
    var isTrace: Boolean = false
    var isActive: Boolean = true
}