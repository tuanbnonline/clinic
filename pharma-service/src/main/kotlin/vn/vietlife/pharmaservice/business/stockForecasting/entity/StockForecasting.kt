package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ForecastTypeEnumType
import vn.vietlife.core.constant.ForecastType
import vn.vietlife.pharmaservice.business.constant.StockForecastStatus
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

@Entity
@Table(name = "stock_forecasting")
@ErrorCode("SFC")
class StockForecasting(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var stockPeriodId: UUID? = null,
    var date: LocalDate? = null,
    var time: LocalTime? = null,
    var purposeId: UUID? = null,
    var storageOrder: UUID? = null,
    var employeeOrder: UUID? = null,
    var pharmaType: UUID? = null,
    var status: StockForecastStatus? = null,
    var suggestionDate: LocalDate? = null,
    var approveId: UUID? = null,
    var approveName: String? = null,
    var approveDate: LocalDate? = null,
    var approveTime: LocalTime? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    @Type(value = ForecastTypeEnumType::class)
    @Column(columnDefinition = "hms.forecast_type")
    var type: ForecastType? = null,
    var docRef: UUID? = null,
) : BaseEntity() {
}