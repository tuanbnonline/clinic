package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "SERVICE_PRICE", name = "Bảng giá dịch vụ")
@Entity
@Table(schema = "system", name = "sys_service_price")
class ServicePrice(
    var siteId: UUID? = null,
    var date: LocalDate? = null,
    var docNum: String? = null,
    var priceType: UUID? = null,
    var state: UUID? = null,
    var attachmentId: UUID? = null,
    var version: Long? = null,
    override var isActive: Boolean = false,
) : ACategory(), ICategoryCanDelete {
    enum class State {
        PENDING,
        APPROVED,
    }
}