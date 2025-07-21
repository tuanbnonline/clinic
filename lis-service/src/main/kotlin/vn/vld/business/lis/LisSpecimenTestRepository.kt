package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.lis.LisSpecimenTest

@Repository
interface LisSpecimenTestRepository : JpaRepository<LisSpecimenTest, Long> {
    fun findAllBySid(id: Long): List<LisSpecimenTest>
}