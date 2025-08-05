package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ForecastTypeEnumType
import vn.vietlife.core.constant.ForecastType
import vn.vietlife.pharmaservice.business.constant.StockForecastStatus
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "stock_forecasting")
@ErrorCode("SFC")
class StockForecasting(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var code: String? = null,
    var stockPeriodId: Long? = null,
    var date: LocalDate? = null,
    var time: LocalTime? = null,
    var purposeId: Long? = null,
    var storageOrder: Long? = null,
    var employeeOrder: Long? = null,
    var pharmaType: Long? = null,
    var status: StockForecastStatus? = null,
    var suggestionDate: LocalDate? = null,
    var approveId: Long? = null,
    var approveName: String? = null,
    var approveDate: LocalDate? = null,
    var approveTime: LocalTime? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    @Type(value = ForecastTypeEnumType::class)
    @Column(columnDefinition = "forecast_type")
    var type: ForecastType? = null,
    var docRef: Long? = null,
) : BaseEntity() {
}