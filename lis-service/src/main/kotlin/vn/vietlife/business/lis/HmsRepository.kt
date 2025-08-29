package vn.vietlife.business.lis

import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.util.*

class GenderCode_YearOfBirth {
    var gender: String? = null
    var yearOfBirth: Int? = null
}

@Component
class HmsRepository(val jdbcTemplate: JdbcTemplate) {

    val SQLfindPatientDTOBySid: String = """
        SELECT sc_gender.code AS gender,hp.year_of_birth AS yearOfBirth
        FROM hms.patient hp
        LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND sc_gender.is_deleted = FALSE AND sc_gender.is_active = FALSE
        LEFT JOIN hms.register_order hro ON hro.id=hp.gender AND hro.is_deleted = FALSE AND hro.is_active = FALSE
        LEFT JOIN hms.specimen hs ON hs.register_order_id=hro.id AND hs.is_deleted = FALSE AND hs.is_active = FALSE
        WHERE hs.sid= :sid AND hp.is_deleted = FALSE AND hp.is_active = FALSE
    """

    fun findPatientDTOBySid(sid: String): Optional<GenderCode_YearOfBirth> {
        val result = jdbcTemplate.query(
            SQLfindPatientDTOBySid,
            BeanPropertyRowMapper(
                GenderCode_YearOfBirth::class.java
            ),
            sid
        ).firstOrNull()
        return Optional.ofNullable(result)
    }
}