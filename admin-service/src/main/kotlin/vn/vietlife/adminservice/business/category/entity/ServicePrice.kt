package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_service_price")
class ServicePrice(
    var siteId: Long? = null,
    var date: Date? = null,
    var docNum: String? = null,
) : ACategory(),ICategory {
}