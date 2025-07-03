package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.constant.PeriodType
import vn.vietlife.utils.exception.ErrorCode

@Entity
@Table(name = "sys_stock_period")
@ErrorCode("SSP")
class StockPeriod(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Enumerated(EnumType.STRING)
    var type: PeriodType? = null,
    var year: Long? = null,
    var quarter: Long? = null,
    var month: Long? = null,
    var value: String? = null,
) {
}