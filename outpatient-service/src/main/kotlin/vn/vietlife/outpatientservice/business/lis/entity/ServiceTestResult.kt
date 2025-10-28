package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PostgreSQLEnumType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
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
    @Column(columnDefinition = "hms.service_result_test_status")
    @Type(ServiceResultTestStatusEnumType::class)
    var status: ServiceResultTestStatus? = null,

    @Column(length = 5000)
    var note: String? = null,
) : SoftDeletableEntity()

class ServiceResultTestStatusEnumType :
    PostgreSQLEnumType<ServiceResultTestStatus>(ServiceResultTestStatus::class)

enum class ServiceResultTestStatus(val value: String) {
    DRAFT("Tạm"), CONFIRM("Đã xác nhận"), CANCEL("Hủy");

    companion object {
        fun toMap(): Map<String, String> {
            return ClsServiceResultHeaderStatus.entries.associate { it.name to it.value }
        }
    }
}
