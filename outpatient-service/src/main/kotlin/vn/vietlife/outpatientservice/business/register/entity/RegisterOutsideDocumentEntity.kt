package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "REGISTER_OUTSIDE_DOCUMENT", name = "Tài liệu ngoài đăng ký")
@Entity
@Table(schema = "hms", name = "register_outside_document")
class RegisterOutsideDocumentEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var outsideDocument: UUID? = null,
    var registerId: UUID? = null,
) : BaseEntity()