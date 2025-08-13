package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.Column
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import org.hibernate.annotations.JdbcType
import org.hibernate.annotations.Type
import org.hibernate.dialect.PostgreSQLEnumJdbcType
import vn.vietlife.core.config.enum.PostgreSQLEnumType
import vn.vietlife.core.config.enum.StockForecastingTotalStatusEnumType
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*


@MappedSuperclass
abstract class ServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var resultHeaderId: UUID? = null,

    var serviceId: UUID? = null,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "service_result_test_status")
    @Type(ServiceResultTestStatusEnumType::class)
    var status: ServiceResultTestStatus? = null,

    @Column(length = 5000)
    var note: String? = null,
) : SoftDeletableEntity()

class ServiceResultTestStatusEnumType :
    PostgreSQLEnumType<ServiceResultTestStatus>(ServiceResultTestStatus::class)

enum class ServiceResultTestStatus {
    DRAFT, CONFIRM, CANCEL
}
