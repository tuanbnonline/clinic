package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "sys_service_price")
class ServicePrice(
    var siteId: Long? = null,
    var date: Instant? = null,
    var docNum: String? = null,
) : ACategory(), ICategoryCanDelete {
}