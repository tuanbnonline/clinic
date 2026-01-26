package vn.vietlife.logservice.action_log.activitylog.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.logservice.action_log.activitylog.dto.projection.ActivityLogProjection
import vn.vietlife.logservice.entity.ActionLog
import java.util.UUID

@Repository
interface ActivityLogRepository: JpaRepository<ActionLog, UUID>, ActivityLogRepositoryCustom {

    @Query(
        value = """
            select
                user_employee.full_name userName,
                action_log.action actionName,
                action_log.start_time startTime,
                action_log.service_name serviceName,
                sys_site.full_name siteName,
                action_log.end_time endTime,
                action_log.error_message errorMessage,
                action_log.ip_address ipAddress,
                action_log.metadata metadata,
                action_log.method_hash methodHash,
                action_log.request request,
                action_log.resource resource,
                action_log.response response,
                action_log.source source,
                action_log.status status,
                action_log.timestamp timestamp,
                action_log.trace_id traceId
            from log.action_log
            left join system.sys_user sys_user on sys_user.id = action_log.user_id
            left join system.sys_employee user_employee on user_employee.id = sys_user.employee_id
            left join system.sys_site on sys_site.id = action_log.site_id
            where action_log.id = :id
        """,
        nativeQuery = true
    )
    fun getActivityLogById(id: UUID): ActivityLogProjection?

}