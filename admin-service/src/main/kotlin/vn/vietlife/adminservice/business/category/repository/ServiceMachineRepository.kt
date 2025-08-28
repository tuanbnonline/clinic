package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.Machine
import java.util.*


@Repository
interface ServiceMachineRepository : JpaRepository<Machine, UUID> {

}
