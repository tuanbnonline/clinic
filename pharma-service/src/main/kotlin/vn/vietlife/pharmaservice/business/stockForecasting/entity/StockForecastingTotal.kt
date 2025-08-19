package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StockForecastingTotalStatusEnumType
import vn.vietlife.core.config.enum.StockForecastingTotalTypeEnumType
import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalType
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

@Entity
@Table(name = "stock_forecasting_total")
@ErrorCode("SFT")
class StockForecastingTotal(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Type(StockForecastingTotalTypeEnumType::class)
    @Column(columnDefinition = "hms.stock_forecasting_total_type")
    var type: StockForecastingTotalType? = null,
    var code: String? = null,
    var stockPeriodId: UUID? = null,
    var storageId: UUID? = null,
    var date: LocalDate? = null,
    var time: LocalTime? = null,
    var employeeId: UUID? = null,
    var pharmaType: UUID? = null,
    @Type(StockForecastingTotalStatusEnumType::class)
    @Column(columnDefinition = "hms.stock_forecasting_total_status")
    var status: StockForecastingTotalStatus? = null,
    var approveId: UUID? = null,
    var approveName: String? = null,
    var approveDate: LocalDate? = null,
    var approveTime: LocalTime? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {}