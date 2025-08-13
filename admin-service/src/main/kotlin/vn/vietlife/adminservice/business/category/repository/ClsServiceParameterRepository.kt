package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter


@Repository
interface ClsServiceParameterRepository : JpaRepository<ClsServiceParameter, Long> {

    fun findAllByServiceIdIn(serviceIds: Collection<Long>): List<ClsServiceParameter>
}