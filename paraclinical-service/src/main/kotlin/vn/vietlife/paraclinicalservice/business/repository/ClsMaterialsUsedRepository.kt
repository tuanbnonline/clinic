package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsed
import java.util.*

interface ClsMaterialsUsedRepository : JpaRepository<ClsMaterialsUsed, UUID> {

    fun findByRegisterServiceId(registerServiceId: UUID): ClsMaterialsUsed?
}