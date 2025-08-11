package vn.vld.business.hms

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.hms.SpecimenTest
import java.util.*

@Repository
interface ClsSpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {
}
