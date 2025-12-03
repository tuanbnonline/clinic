package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.adminservice.business.category.entity.ServiceAdditionalFee
import java.util.UUID

interface ServiceAdditionalFeeRepository : JpaRepository<ServiceAdditionalFee, UUID> {

    @Query(
        """
        SELECT * 
        FROM system.sys_service_additional_fee
        WHERE service_id = :serviceId
          AND is_active = TRUE
          AND is_deleted = FALSE
          ORDER BY step ASC
        """,
        nativeQuery = true
    )
    fun findByServiceIdNative(@Param("serviceId") serviceId: UUID?): List<ServiceAdditionalFee>

}