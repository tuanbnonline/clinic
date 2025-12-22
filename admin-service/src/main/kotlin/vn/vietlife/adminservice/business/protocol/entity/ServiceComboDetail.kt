package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.util.*

@Entity
@Table(schema = "system", name = "sys_service_combo_detail")
data class ServiceComboDetail(
    var comboId: UUID? = null,
    var serviceId: UUID? = null,
    var priceTypeId: UUID? = null,
    var priceHistoryId: UUID? = null,
    var priceBasic: Double? = null,
    var priceCombo: Double? = null,
    var quantity: Int? = null,
    var discountRate: Double? = null,
    var discountValue: Double? = null,
) : ACategory(), ICategoryCanDelete {
    constructor() : this(null, null)
}