package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ForecastTypeEnumType
import vn.vietlife.core.config.enum.StockForecastStatusEnumType
import vn.vietlife.core.constant.ForecastType
import vn.vietlife.core.constant.pharma.StockForecastStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

@ResourceDef(code = "STOCK_FORECAST", name = "Phiếu dự trù")
@Entity
@Table(schema = "hms", name = "stock_forecasting")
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
    var storageRequested: UUID? = null,
    var employeeOrder: UUID? = null,
    var pharmaType: UUID? = null,
    @Type(value = StockForecastStatusEnumType::class)
    @Column(columnDefinition = "hms.stock_forecast_status")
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
    var supplierId: UUID? = null,
) : BaseEntity()