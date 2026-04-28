package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.SingleColumnRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.dto.projection.ServiceResultHeaderProjection
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.lab.routine.ResultHeaderPatientProjection
import java.util.*

@Repository
interface ServiceResultHeaderRepository : JpaRepository<ServiceResultHeader, UUID> {
    fun findByIdAndIsDeletedAndIsActive(
        id: UUID,
        isDeleted: Boolean = false,
        isActive: Boolean = true,
    ): ServiceResultHeader?

    fun findByRegisterServiceIdAndIsDeletedAndIsActive(
        id: UUID,
        isDeleted: Boolean = false,
        isActive: Boolean = true,
    ): ServiceResultHeader?

    @Query(
        """
            SELECT EXTRACT(YEAR FROM CURRENT_DATE) - hp.year_of_birth AS age, sc_gender.code AS sex
            FROM hms.patient hp
            LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND hp.is_active = TRUE AND hp.is_deleted = FALSE
            LEFT JOIN hms.register_order hro ON hro.patient_id = hp.id AND hro.is_active = TRUE AND hro.is_deleted = FALSE
            WHERE hro.id = :registerOrderId AND hp.is_active = TRUE AND hp.is_deleted = FALSE
            """, nativeQuery = true
    )
    fun findPatientDTOByRegisterOrderId(registerOrderId: UUID): Optional<ResultHeaderPatientProjection>
    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): Optional<ServiceResultHeader>
    fun findFirstByRegisterOrderId(registerOrderId: UUID): Optional<ServiceResultHeader>
    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader>

    fun findAllByRegisterOrderIdIn(registerOrderIds: List<UUID>): List<ServiceResultHeader>
    fun findAllByRegisterServiceIdIn(registerServiceIds: Collection<UUID>): List<ServiceResultHeader>


    @Modifying
    @Query(
        """
        UPDATE ServiceResultHeader SET isDeleted = TRUE
        WHERE id IN :resultHeaderIds
    """
    )
    fun softDeleteAllByResultHeaderIdIn(resultHeaderIds: List<UUID>)
    fun findByRegisterOrderIdAndRegisterServiceId(
        registerOrderId: UUID,
        registerServiceId: UUID
    ): Optional<ServiceResultHeader>

    @Query(
        value = """
         SELECT hsrh.*
        FROM hms.service_result_header hsrh
        JOIN hms.specimen hs ON hs.register_order_id=hsrh.register_order_id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
        WHERE sid = (
            SELECT sb.sid FROM hms.specimen_barcode sb
            WHERE sb.barcode = :barcode
        )
    """, nativeQuery = true
    )
    fun findAllResultHeaderIdByBarcode(barcode: String): List<ServiceResultHeader>

    @Query(
        """
        select srh.*,rs.patient_id as patientId
        from hms.service_result_header srh
            left join hms.register_service rs on srh.register_service_id = rs.id and rs.is_deleted = false and rs.is_active = true
        where srh.is_deleted = false and srh.is_active = true
        and srh.id = :id
    """, nativeQuery = true
    )
    fun findDetailByIdAndIsDeletedAndIsActive(id: UUID): ServiceResultHeaderProjection?
}


@Component
class LabServiceResultHeaderJdbcTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {

    val SQLfindAllResultHeaderIdByBarcode: String = """
           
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