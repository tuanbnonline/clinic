package vn.vietlife.utils.validator.commons.telecomCode

import jakarta.persistence.*
import jakarta.validation.constraints.NotNull

@Entity
@Table(name = "sys_telecom_code", schema = "system")
class TelecomCode(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @field:NotNull
    var code: String? = null,
    var isActive: Boolean? = true,
) {

}