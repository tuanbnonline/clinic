package vn.vietlife.log_util

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(schema = "log", name = "log_action_config")
class LogActionConfig {
    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
    //md5Hash
    @Column(length = 32)
    var id: String? = null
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