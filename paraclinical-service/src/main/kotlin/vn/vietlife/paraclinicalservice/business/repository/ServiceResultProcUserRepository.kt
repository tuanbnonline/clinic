package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcUser
import java.util.*

@Repository
interface ServiceResultProcUserRepository : JpaRepository<ServiceResultProcUser, UUID> {
    fun deleteAllByServiceResultProcId(serviceResultProcId: UUID)
}