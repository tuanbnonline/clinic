package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.Specimen
import java.util.*

@Repository
interface SpecimenRepository : JpaRepository<Specimen, UUID> {
    fun findBySid(sid: String): Optional<Specimen>

    fun findByRegisterOrderId(registerOrderId: UUID): Optional<Specimen>

    @Query(
        """
        SELECT name FROM system.sys_category WHERE id=:categoryId
    """, nativeQuery = true
    )
    fun findSampleTypeNameByCategoryId(categoryId: UUID): Optional<String>

    @Query(
        """
        SELECT
            hrs.id AS registerServiceId,
            hrs.service_id AS serviceId,
            ss.code AS serviceCode,
            ss.name AS serviceName,
            ss.is_lis AS lis,
            hrs.service_group_id,
            ssg.code AS serviceGroupCode,
            hro.id AS registerOrderId,
            hro.register_order_number AS registerOrderNumber,
            ss.separate_print AS separatePrint,
            hrs.extra_register_order_id AS extraRegisterOrderId,
            hcp.sid AS sid
        FROM hms.register_service hrs
        LEFT JOIN hms.register_order hro ON hro.id=hrs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
		JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        JOIN system.sys_category sc_service_group_type ON sc_service_group_type.id=ssg.type_id AND sc_service_group_type.is_deleted = FALSE
		AND sc_service_group_type.is_active = TRUE AND sc_service_group_type.code=:serviceType
		LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hro.id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
		WHERE hcp.sid=:sid AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
    """, nativeQuery = true
    )
    fun findAllPrescribedServiceBySidAndServiceType(
        sid: String,
        serviceType: String,
        pageable: Pageable,
    ): Page<PrescribedServiceReceptionResponse>

    @Query(
        """SELECT 
                    sp.sid,
                    rs.service_group_id,
                    rs.id AS registerServiceId,
                    rs.service_id,
                    rs.register_order_id,
                    rs.register_order_number,
                    rs.dept_service,
                    sg.code AS serviceGroupCode,
                    s.is_lis AS lis,
                    s.test_parameter,
                    s.separate_print,
                    ro.is_out_service AS outService
                FROM hms.register_service rs
                JOIN hms.register_order ro ON ro.id=rs.register_order_id AND ro.is_active = TRUE AND ro.is_deleted = FALSE
                JOIN system.sys_service s ON s.id = rs.service_id AND s.is_active = TRUE AND s.is_deleted = FALSE
                JOIN system.sys_service_group sg ON sg.id = rs.service_group_id AND sg.is_active = TRUE AND sg.is_deleted = FALSE
                JOIN hms.specimen sp ON sp.register_order_id=ro.id AND sp.is_active = TRUE AND sp.is_deleted = FALSE
                WHERE sp.sid=:sid AND rs.id IN :registerServiceIds
""", nativeQuery = true
    )
    fun findAllRegisterServiceBySidAndServiceIdIn(
        sid: String,
        registerServiceIds: Collection<UUID>
    ): List<ExecutionRegisterServiceProjection>

    fun findAllByRegisterOrderIdIn(registerOrderIds: List<UUID>): List<Specimen>
    fun findAllBySidIn(sids: Collection<String>): List<Specimen>
}

@Component
class SpecimenJDBCClient(private val jdbcClient: JdbcClient) {
    private val SQLFindSpecimenReceptionBySid =
        """
        SELECT
            clsp.sid AS sid,
            hro.reg_num AS registerCode,
            hp.code AS pid,
            hp.full_name AS patientName,
            scg.name AS gender,
            hp.year_of_birth  AS yearOfBirth,
            hp.phone_number AS phoneNumber,
            hp.full_address AS fullAddress,
            heo.preliminary_diagnosis  AS diagnosis,
            sg.code AS serviceGroupCode,
            hro.dept_order AS deptBy,
            sd_dept_order.name AS deptName,
            hro.user_order AS orderBy,
            se_user_order.full_name AS orderName,
            COALESCE(clsp.sample_type,sg.sample_type_id) AS sampleType,
            clsp.sampling_site AS samplingSite,
            clsp.order_at AS orderAt,
            clsp.collected_by AS collectedBy,
            se_collected_by.full_name AS collectedName,
            clsp.collected_at AS collectedAt,
            clsp.estimate_at AS estimateAt
        FROM hms.specimen clsp
        LEFT JOIN hms.register hr ON hr.id=clsp.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN system.sys_service_group sg ON sg.id=hro.service_group_id AND sg.is_deleted = FALSE AND sg.is_active = TRUE
        LEFT JOIN hms.exam_overview heo ON heo.exam_id=hro.exam_id AND heo.is_deleted = FALSE AND heo.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_department sd_dept_order ON sd_dept_order.id=hro.dept_order AND sd_dept_order.is_deleted = FALSE AND sd_dept_order.is_active = TRUE
        LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted = FALSE AND scg.is_active = TRUE
        LEFT JOIN system.sys_employee se_user_order ON se_user_order.id=hro.user_order AND se_user_order.is_deleted = FALSE AND se_user_order.is_active = TRUE
        LEFT JOIN system.sys_employee se_collected_by ON se_collected_by.id=clsp.collected_by AND se_collected_by.is_deleted = FALSE AND se_collected_by.is_active = TRUE
        WHERE clsp.sid = :sid AND clsp.is_deleted = FALSE AND clsp.is_active = TRUE
    """

    fun findBySid(sid: String): Optional<SpecimenReceptionResponse> {
        return jdbcClient.sql(SQLFindSpecimenReceptionBySid)
            .param("sid", sid)
            .query(SpecimenReceptionResponse::class.java)
            .optional()
    }

    fun findIsOutServiceByRegisterOrderId(registerOrderId: UUID): Optional<Boolean> {
        return jdbcClient.sql("""SELECT is_out_service FROM hms.register_order WHERE id = ?""")
            .param(registerOrderId)
            .query(Boolean::class.java)
            .optional()
    }


}