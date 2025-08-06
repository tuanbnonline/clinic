package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StockForecastingTotalStatusEnumType
import vn.vietlife.core.config.enum.StockForecastingTotalTypeEnumType
import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalType
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "stock_forecasting_total")
@ErrorCode("SFT")
class StockForecastingTotal(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Type(StockForecastingTotalTypeEnumType::class)
    @Column(columnDefinition = "stock_forecasting_total_type")
    var type: StockForecastingTotalType? = null,
    var code: String? = null,
    var stockPeriodId: Long? = null,
    var storageId: Long? = null,
    var date: LocalDate? = null,
    var time: LocalTime? = null,
    var employeeId: Long? = null,
    var pharmaType: Long? = null,
    @Type(StockForecastingTotalStatusEnumType::class)
    @Column(columnDefinition = "stock_forecasting_total_status")
    var status: StockForecastingTotalStatus? = null,
    var approveId: Long? = null,
    var approveName: String? = null,
    var approveDate: LocalDate? = null,
    var approveTime: LocalTime? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {}