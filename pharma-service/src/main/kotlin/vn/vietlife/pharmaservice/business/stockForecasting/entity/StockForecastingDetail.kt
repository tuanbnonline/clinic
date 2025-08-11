package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(name = "stock_forecasting_detail")
@ErrorCode("SFD")
class StockForecastingDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var stockForecastingId: UUID? = null,
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var planning: Int? = null,
    var quantity: Int? = null,
    var stockAmount: Int? = null,
    var stockBase: Int? = null,
    var usedQuantity: Int? = null,
    var quantityApproved: Int? = null,

    ) : BaseEntity() {
}