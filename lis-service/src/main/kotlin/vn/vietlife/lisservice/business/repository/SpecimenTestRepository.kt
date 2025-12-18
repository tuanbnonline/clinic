package vn.vietlife.lisservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.entity.SpecimenTest
import java.util.*

@Repository
interface SpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {
    fun findAllByBarcode(sid: String): List<SpecimenTest>
}