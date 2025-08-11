package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.Column
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import org.hibernate.annotations.JdbcType
import org.hibernate.dialect.PostgreSQLEnumJdbcType
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

enum class ServiceResultTestStatus {
    DRAFT, CONFIRM, CANCEL
}

@MappedSuperclass
abstract class ServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var resultHeaderId: UUID? = null,

    var serviceId: UUID? = null,

    @Enumerated(EnumType.STRING)
    @JdbcType(
        PostgreSQLEnumJdbcType::class
    )

    var status: ServiceResultTestStatus? = null,

    @Column(length = 5000)
    var note: String? = null,
) : SoftDeletableEntity()