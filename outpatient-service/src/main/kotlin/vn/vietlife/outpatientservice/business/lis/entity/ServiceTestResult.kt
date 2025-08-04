package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.*
import org.hibernate.annotations.JdbcType
import org.hibernate.dialect.PostgreSQLEnumJdbcType
import vn.vietlife.utils.audit.SoftDeletableEntity

enum class ServiceResultTestStatus {
    DRAFT, CONFIRM, CANCEL
}

@MappedSuperclass
abstract class ServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    @Enumerated(EnumType.STRING)
    @JdbcType(
        PostgreSQLEnumJdbcType::class
    )

    var status: ServiceResultTestStatus? = null,

    @Column(length = 5000)
    var note: String? = null,
) : SoftDeletableEntity()