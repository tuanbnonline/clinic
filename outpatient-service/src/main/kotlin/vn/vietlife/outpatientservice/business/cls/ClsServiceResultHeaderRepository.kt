package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.ResultHeaderPatientDTO
import java.util.*

@Repository
interface ClsServiceResultHeaderRepository : JpaRepository<ServiceResultHeader, UUID> {
    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): Optional<ServiceResultHeader>
    fun findFirstByRegisterOrderId(registerOrderId: UUID): Optional<ServiceResultHeader>
    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader>

    @Query(
        """
            SELECT hsrh
            FROM ServiceResultHeader hsrh
            LEFT JOIN Specimen hs ON hs.registerOrderId = hsrh.registerOrderId AND hs.isActive = TRUE AND hs.isDeleted = FALSE
            WHERE hs.sid = :sid AND hsrh.isActive = TRUE AND hsrh.isDeleted = FALSE
        """
    )
    fun findBySid(sid: String): Optional<ServiceResultHeader>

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
}
