package vn.vietlife.utils.validator.commons.telecomCode

import jakarta.persistence.*
import jakarta.validation.constraints.NotNull
import java.util.*

@Entity
@Table(schema = "hms", name = "sys_telecom_code", schema = "system")
class TelecomCode(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @field:NotNull
    var code: String? = null,
    var isActive: Boolean? = true,
)