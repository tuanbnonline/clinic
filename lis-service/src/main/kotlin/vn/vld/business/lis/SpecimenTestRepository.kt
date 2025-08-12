package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.business.lis.entity.SpecimenTest

@Repository
interface SpecimenTestRepository : JpaRepository<SpecimenTest, Long> {
    fun findAllBySid(sid: String): List<SpecimenTest>
}