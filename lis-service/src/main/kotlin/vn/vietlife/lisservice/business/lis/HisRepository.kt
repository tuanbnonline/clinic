package vn.vietlife.lisservice.business.lis

import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import java.util.*

class GenderCode_YearOfBirth {
    var gender: String? = null
    var yearOfBirth: Int? = null
}

class MachineDTO {
    var id: UUID? = null
    var codeLis: String? = null
}

@Component
class HisRepository(val namedParameterJdbcTemplate : NamedParameterJdbcTemplate) {

    val SQLfindPatientDTOBySid: String = """
        SELECT sc_gender.code AS gender,hp.year_of_birth AS yearOfBirth
        FROM hms.patient hp
        LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND sc_gender.is_deleted = FALSE AND sc_gender.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.patient_id=hp.id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.specimen hs ON hs.register_order_id=hro.id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
        WHERE hs.sid= :sid AND hp.is_deleted = FALSE AND hp.is_active = TRUE
    """

    fun findPatientDTOBySid(sid: String): Optional<GenderCode_YearOfBirth> {
        val result = namedParameterJdbcTemplate.query(
            SQLfindPatientDTOBySid,
            MapSqlParameterSource()
                .addValue("sid", sid),
            BeanPropertyRowMapper(
                GenderCode_YearOfBirth::class.java
            )
        ).firstOrNull()
        return Optional.ofNullable(result)
    }

    val SQLfindMachineDTOByMachineId: String = """
        SELECT slm.id AS id,slm.code_lis AS codeLis
        FROM system.sys_machine slm
        WHERE slm.id= :machineId AND slm.is_deleted = FALSE AND slm.is_active = TRUE
    """

    fun findMachineDTOByMachineId(machineId: UUID): Optional<MachineDTO> {
        val result = namedParameterJdbcTemplate.query(
            SQLfindMachineDTOByMachineId,
            MapSqlParameterSource()
                .addValue("machineId", machineId),
            BeanPropertyRowMapper(
                MachineDTO::class.java
            ),
        ).firstOrNull()
        return Optional.ofNullable(result)
    }
}