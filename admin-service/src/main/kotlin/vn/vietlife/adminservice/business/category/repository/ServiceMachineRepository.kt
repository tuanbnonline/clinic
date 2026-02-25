package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.entity.Machine
import java.util.*


@Repository
interface ServiceMachineRepository : JpaRepository<Machine, UUID> {

    @Query(
        """
        SELECT sc.code
        FROM ServiceMachine sm
         LEFT JOIN Category sc ON sm.machineGroupId = sc.id
        WHERE sm.serviceId = :serviceId
    """
    )
    fun getMachineGroupCodeByServiceId(serviceId: UUID): String?
}
