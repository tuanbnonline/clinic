package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.LisServiceParameter
import java.util.*


@Repository
interface LisServiceParameterRepository : JpaRepository<LisServiceParameter, UUID> {

    fun findAllByServiceIdInAndIsDeletedFalse(serviceIds: Collection<UUID>): List<LisServiceParameter>
}