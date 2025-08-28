package vn.vietlife.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.business.lis.entity.SpecimenTest
import java.util.UUID

@Repository
interface SpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {
    fun findAllBySid(sid: String): List<SpecimenTest>
}