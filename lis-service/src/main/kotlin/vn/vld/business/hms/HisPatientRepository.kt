package vn.vld.business.hms

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vld.entity.hms.HisPatient
import java.util.Optional

interface YearOfBirth_Gender {
    val gender: String
    val yearOfBirth: Int
}

@Repository
interface HisPatientRepository : JpaRepository<HisPatient, Long> {
    @Query(
        """
        SELECT 
            c.code AS gender,
            year_of_birth AS yearOfBirth
        FROM hms.his_patient p
        JOIN system.sys_category c ON p.gender=c.id
        WHERE p.id=:id
    """, nativeQuery = true
    )
    fun findProjById(id: Long): Optional<YearOfBirth_Gender>

}
