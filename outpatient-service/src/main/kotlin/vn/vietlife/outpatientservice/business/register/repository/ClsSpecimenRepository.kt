package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsSpecimen

@Repository
interface ClsSpecimenRepository : JpaRepository<ClsSpecimen, Long> {
}
