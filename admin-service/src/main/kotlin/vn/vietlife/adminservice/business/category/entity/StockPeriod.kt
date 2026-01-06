package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PeriodTypeEnumType
import vn.vietlife.core.constant.admin.PeriodType
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "STOCK_PERIOD", name = "Kỳ tồn kho")
@Entity
@Table(schema = "system", name = "sys_stock_period")
@ErrorCode("SSP")
class StockPeriod(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Type(PeriodTypeEnumType::class)
    @Column(columnDefinition = "system.period_type")
    var type: PeriodType? = null,
    var year: Long? = null,
    var quarter: Long? = null,
    var month: Long? = null,
    var value: String? = null,
    var name: String? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
    var isBlock: Boolean? = false, //status of locking book true:blocked, false:unblocked
    var description: String? = null,
    var isActive: Boolean? = false,
    var isDeleted: Boolean? = false,
): BaseEntity()