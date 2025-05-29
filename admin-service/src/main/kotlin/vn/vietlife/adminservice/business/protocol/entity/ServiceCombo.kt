package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.time.LocalDate

@Entity
@Table(name = "sys_service_combo")
data class ServiceCombo(
    var siteId: Long? = null,
    var comboTypeId: Long? = null,
    var protocolId: Long? = null,
    var activeDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var discountRate: Float? = null,
    var price: Double? = null,
    var priceSell: Double? = null,
    var servicePriceType: Long? = null,
) : ACategory(), ICategoryCanDelete {
}