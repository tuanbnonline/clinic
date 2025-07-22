package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.LisServiceParameter


@Repository
interface LisServiceParameterRepository : JpaRepository<LisServiceParameter, Long> {

    fun findAllByServiceIdInAndIsDeletedFalse(serviceIds: Collection<Long>): List<LisServiceParameter>
}