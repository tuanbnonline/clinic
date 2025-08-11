package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.system.LisServiceParameter
import java.util.*

@Repository
interface LisServiceParameterRepository : JpaRepository<LisServiceParameter, UUID> {
    fun findAllByServiceIdInAndIsDeletedFalse(serviceIds: Collection<UUID>): List<LisServiceParameter>
}