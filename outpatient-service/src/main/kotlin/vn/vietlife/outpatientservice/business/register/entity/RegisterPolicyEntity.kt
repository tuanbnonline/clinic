package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.RegisterTypePolicyEnumType
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "REGISTER_POLICY", name = "Chính sách đăng ký")
@Entity
@Table(schema = "hms", name = "register_policy")
@ErrorCode("HRP")
@EntityListeners(HasSiteIdEntityListener::class)
class RegisterPolicyEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
    var registerId: UUID? = null,
    var registerDate: LocalDate? = null,
    @Type(RegisterTypePolicyEnumType::class)
    @Column(columnDefinition = "hms.register_type_policy")
    var typePolicy: RegisterTypePolicy? = null,
    var refId: UUID? = null,
    var refValue: String? = null,
    var appointmentId: UUID? = null,
) : BaseEntity(), HasSiteIdEntity