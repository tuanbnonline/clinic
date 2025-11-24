package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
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
}
