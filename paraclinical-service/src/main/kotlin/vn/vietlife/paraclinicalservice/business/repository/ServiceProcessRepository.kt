package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ServiceProcess
import java.util.*

@Repository
interface ServiceProcessRepository : JpaRepository<ServiceProcess, UUID> {
}