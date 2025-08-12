package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.business.lis.entity.Specimen
import java.util.Optional

@Repository
interface SpecimenRepository : JpaRepository<Specimen, Long> {
    fun findBySid(specimenCode: String): Optional<Specimen>
}