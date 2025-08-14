package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import java.util.*


@Repository
interface ClsServiceParameterRepository : JpaRepository<ClsServiceParameter, UUID> {

    fun findAllByServiceIdIn(serviceIds: Collection<UUID>): List<ClsServiceParameter>
}