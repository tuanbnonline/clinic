package vn.vietlife.logservice.audit_log.auditlog.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.logservice.audit_log.auditlog.dto.projection.AuditLogProjection
import vn.vietlife.logservice.entity.AuditLog
import java.util.UUID

@Repository("auditLogRepositoryV2")
interface AuditLogRepository: JpaRepository<AuditLog, UUID>, AuditLogRepositoryCustom {

    @Query(
        value = """
            select
                user_employee.full_name userName,
                audit_log.action actionName,
                audit_log.start_time startTime,
                audit_log.service_name serviceName,
                sys_site.full_name siteName,
                audit_log.end_time endTime,
                audit_log.error_message errorMessage,
                audit_log.ip_address ipAddress,
                audit_log.metadata metadata,
                audit_log.method_hash methodHash,
                audit_log.request request,
                audit_log.resource resource,
                audit_log.response response,
                audit_log.source source,
                audit_log.status status,
                audit_log.timestamp timestamp,
                audit_log.trace_id traceId
            from log.audit_log
            left join system.sys_user sys_user on sys_user.id = audit_log.user_id
            left join system.sys_employee user_employee on user_employee.id = sys_user.employee_id
            left join system.sys_site on sys_site.id = audit_log.site_id
            where audit_log.id = :id
        """,
        nativeQuery = true
    )
    fun getAuditLogById(id: UUID): AuditLogProjection?

}