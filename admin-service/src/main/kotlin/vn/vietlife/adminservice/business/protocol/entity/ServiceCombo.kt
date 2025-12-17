package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "system", name = "sys_service_combo")
data class ServiceCombo(
    var siteId: UUID? = null,
    var comboTypeId: UUID? = null,
    var protocolId: UUID? = null,
    var activeDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var discountRate: Float? = null,
    var price: Double? = null,
    var priceSell: Double? = null,
    var servicePriceType: UUID? = null,
) : ACategory(), ICategoryCanDelete