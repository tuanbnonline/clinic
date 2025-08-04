package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.lis.Specimen
import java.util.Optional

@Repository
interface LisSpecimenRepository : JpaRepository<Specimen, Long> {
    fun findByCode(specimenCode: String): Optional<Specimen>
}