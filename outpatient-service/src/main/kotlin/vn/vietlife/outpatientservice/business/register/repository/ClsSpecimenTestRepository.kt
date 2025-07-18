package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsSpecimenTest

@Repository
interface ClsSpecimenTestRepository : JpaRepository<ClsSpecimenTest, Long> {
}
