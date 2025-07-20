package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.ServiceParameter


@Repository
interface ServiceParameterRepository : JpaRepository<ServiceParameter, Long> {

    fun findAllByServiceIdInAndIsDeletedFalse(serviceIds: Collection<Long>): List<ServiceParameter>
}