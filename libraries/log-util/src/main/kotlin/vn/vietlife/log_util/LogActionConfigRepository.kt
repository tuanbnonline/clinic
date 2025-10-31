package vn.vietlife.log_util

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface LogActionConfigRepository : JpaRepository<LogActionConfig, String> {
    @Query("SELECT m.id FROM LogActionConfig m WHERE m.serviceName=:serviceName")
    fun findAllIdByServiceName(serviceName: String): Set<String>

    @Modifying
    @Query("UPDATE LogActionConfig m SET m.isActive=FALSE WHERE m.id IN :ids")
    fun deactivateByIdIn(ids: Set<String>)

    @Query("SELECT m FROM LogActionConfig m WHERE m.serviceName=:serviceName")
    fun findAllBySearchModel(searchModel: vn.vietlife.logservice.log_action_config.SearchModel, pageable: Pageable): Page<LogActionConfig>
}