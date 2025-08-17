package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.LabMachine
import java.util.*


@Repository
interface ServiceMachineRepository : JpaRepository<LabMachine, UUID> {

}
