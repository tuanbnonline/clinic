package vn.vietlife.lisservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.entity.Specimen
import java.util.*

@Repository
interface SpecimenRepository : JpaRepository<Specimen, UUID> {
    fun findBySid(specimenCode: String): Optional<Specimen>
}