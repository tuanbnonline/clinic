package vn.vld.business.hms

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.hms.ClsSpecimen
import java.util.*

@Repository
interface ClsSpecimenRepository : JpaRepository<ClsSpecimen, UUID> {
}
