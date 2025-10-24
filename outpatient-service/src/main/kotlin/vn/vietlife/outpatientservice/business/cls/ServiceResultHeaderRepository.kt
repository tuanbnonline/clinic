package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.SingleColumnRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.ResultHeaderPatientDTO
import java.util.*


@Component
class ServiceResultHeaderJdbcTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {

    val SQLfindAllResultHeaderIdByBarcode: String = """
            SELECT hsrh.id
        FROM hms.service_result_header hsrh
        LEFT JOIN hms.specimen hs ON hs.register_order_id=hsrh.register_order_id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
        WHERE hs.barcode @> to_jsonb(ARRAY[:barcode])
    """

    fun findAllResultHeaderIdByBarcode(barcode: String): List<UUID> {
        return namedParameterJdbcTemplate.query(
            SQLfindAllResultHeaderIdByBarcode,
            MapSqlParameterSource()
                .addValue("barcode", barcode),
            SingleColumnRowMapper(UUID::class.java)
        )
    }
}

@Repository
interface ServiceResultHeaderRepository : JpaRepository<ServiceResultHeader, UUID> {
    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): Optional<ServiceResultHeader>
    fun findFirstByRegisterOrderId(registerOrderId: UUID): Optional<ServiceResultHeader>
    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader>

    @Query(
        """
            SELECT EXTRACT(YEAR FROM CURRENT_DATE) - hp.year_of_birth AS age, sc_gender.code AS sex
            FROM hms.patient hp
            LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND hp.is_active = TRUE AND hp.is_deleted = FALSE
            LEFT JOIN hms.register_order hro ON hro.patient_id = hp.id AND hro.is_active = TRUE AND hro.is_deleted = FALSE
            WHERE hro.id = :registerOrderId AND hp.is_active = TRUE AND hp.is_deleted = FALSE
            """, nativeQuery = true
    )
    fun findPatientDTOByRegisterOrderId(registerOrderId: UUID): Optional<ResultHeaderPatientDTO>

    @Query(
        """
            SELECT hsrh.id AS resultHeaderId,
                    hsrh.code AS resultHeaderCode,
                    hsrh.register_order_id AS registerOrderId,
                    se_signed_by.full_name AS signedName,
                    hsrh.signed_at AS signedAt,
                    se_reported_by.full_name AS reportedName,
                    hsrh.reported_at AS reportedAt,


                    sss.name AS siteName,
                    sss.full_add AS siteAddress,
                    sss.phone_number AS sitePhone,
                    sss.website,
                    sss.email AS siteEmail,

                    hr.code AS registerCode,
                    hr.full_address AS address,

                    hp.code AS pid,
                    hp.full_name AS patientName,
                    hp.date_of_birth AS dateOfBirth,
                    sc_gender.name AS gender,
                    heo.preliminary_diagnosis
            FROM hms.service_result_header hsrh
            LEFT JOIN system.sys_employee se_signed_by ON se_signed_by.id=hsrh.signed_by AND se_signed_by.is_deleted = FALSE AND se_signed_by.is_active = TRUE
            LEFT JOIN system.sys_employee se_reported_by ON se_reported_by.id=hsrh.reported_by AND se_reported_by.is_deleted = FALSE AND se_reported_by.is_active = TRUE
            LEFT JOIN hms.register_order hro ON hro.id=hsrh.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
            LEFT JOIN hms.register hr ON hr.id=hro.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
            LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
            LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND sc_gender.is_deleted = FALSE AND sc_gender.is_active = TRUE
            LEFT JOIN hms.exam_overview heo ON heo.exam_id=hro.exam_id AND heo.is_deleted = FALSE AND heo.is_active = TRUE
            LEFT JOIN system.sys_site sss ON sss.id=hr.site_id AND sss.is_deleted = FALSE AND sss.is_active = TRUE
            WHERE hsrh.id = :resultHeaderId AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
            """, nativeQuery = true
    )
    fun findPrintResultHeaderByResultHeaderId(resultHeaderId: UUID): Optional<PrintResultHeaderProjection>
}
