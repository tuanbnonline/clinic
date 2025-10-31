package vn.vietlife.log_util

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface LogActionConfigRepository : JpaRepository<LogActionConfig, String> {
    @Query("SELECT m.id FROM LogActionConfig m WHERE m.serviceName=:serviceName")
    fun findAllIdByServiceName(serviceName: String): Set<String>

    @Query("SELECT m.id FROM LogActionConfig m WHERE m.isTrace=:isTrace")
    fun findAllIdByIsTrace(isTrace: Boolean): Set<String>

    @Modifying
    @Query("UPDATE LogActionConfig m SET m.isActive=FALSE,m.isTrace=FALSE WHERE m.id IN :ids")
    fun deactivateByIdIn(ids: Set<String>)
}