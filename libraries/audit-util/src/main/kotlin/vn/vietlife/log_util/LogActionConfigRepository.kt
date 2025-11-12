package vn.vietlife.log_util

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface LogActionConfigRepository : JpaRepository<LogActionConfig, UUID> {
    @Query("SELECT m.methodHash FROM LogActionConfig m WHERE m.serviceName=:serviceName")
    fun findAllMethodHashByServiceName(serviceName: String): Set<String>

    @Query("SELECT m.methodHash FROM LogActionConfig m WHERE m.isTrace=:isTrace")
    fun findAllMethodHashByIsTrace(isTrace: Boolean): Set<String>

    @Modifying
    @Query("UPDATE LogActionConfig m SET m.isActive=FALSE,m.isTrace=FALSE WHERE m.methodHash IN :methodHashes")
    fun deactivateByIdIn(methodHashes: Set<String>)
}