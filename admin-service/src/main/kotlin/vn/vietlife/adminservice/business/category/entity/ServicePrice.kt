package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ServicePriceDetailModifiedStatusEnumType
import vn.vietlife.core.constant.admin.ServicePriceDetailModifiedStatus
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

    @Type(ServicePriceDetailModifiedStatusEnumType::class)
    @Column(columnDefinition = "system.service_price_detail_modified_status")
    var servicePriceDetailModifiedStatus: ServicePriceDetailModifiedStatus = ServicePriceDetailModifiedStatus.NEW,
    override var isActive: Boolean = false,
) : ACategory(), ICategoryCanDelete {
    enum class State {
        PENDING,
        APPROVED,
    }
}