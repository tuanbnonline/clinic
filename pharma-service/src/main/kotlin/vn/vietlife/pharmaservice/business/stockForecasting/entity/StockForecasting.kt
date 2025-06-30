package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.time.LocalDateTime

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
    var time: LocalDateTime? = null,
    var purposeId: Long? = null,
    var storageOrder: Long? = null,
    var employeeOrder: Long? = null,
    var pharmaType: Long? = null,
    var status: String? = null,
    var approveId: String? = null,
    var approveName: String? = null,
    var approveDate: String? = null,
    var approveTime: String? = null,
    var note: String? = null,
    var createAt: String? = null,
    var createBy: String? = null,
    var lastUpdateAt: String? = null,
    var lastUpdateBy: String? = null,
    var isActive: String? = null,
    var isDeleted: String? = null,

    ) {
}