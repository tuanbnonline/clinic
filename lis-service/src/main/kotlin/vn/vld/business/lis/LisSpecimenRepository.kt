package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.lis.LisSpecimen
import java.util.Optional

@Repository
interface LisSpecimenRepository : JpaRepository<LisSpecimen, Long> {
    fun findByCode(specimenCode: String): Optional<LisSpecimen>
}