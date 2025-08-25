package vn.vietlife.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.business.lis.entity.TestResult
import java.util.*

interface GenderCode_YearOfBirth {
    var gender: String?
    var yearOfBirth: Int?
}

interface LisResultTestRepository : JpaRepository<TestResult, UUID> {
    @Query(
        """
        SELECT scgender.code AS gender,hp.year_of_birth AS yearOfBirth
        FROM hms.patient hp
        LEFT JOIN system.sys_category scgender ON scgender.id=hp.gender AND scgender.is_deleted = FALSE AND scgender.is_active = FALSE
        LEFT JOIN hms.register_order hro ON hro.id=hp.gender AND hro.is_deleted = FALSE AND hro.is_active = FALSE
        LEFT JOIN hms.specimen hs ON hs.register_order_id=hro.id AND hs.is_deleted = FALSE AND hs.is_active = FALSE
        WHERE hs.sid= :sid
    """, nativeQuery = true
    )
    fun findDTOBySid(sid: String): Optional<GenderCode_YearOfBirth>
}