package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.adminservice.constant.PeriodType
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(name = "sys_stock_period")
@ErrorCode("SSP")
class StockPeriod(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Enumerated(EnumType.STRING)
    var type: PeriodType? = null,
    var year: Long? = null,
    var quarter: Long? = null,
    var month: Long? = null,
    var value: String? = null,
) {
}