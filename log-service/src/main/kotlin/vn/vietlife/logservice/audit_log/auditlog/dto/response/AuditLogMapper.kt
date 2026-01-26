package vn.vietlife.logservice.audit_log.auditlog.dto.response

import vn.vietlife.logservice.audit_log.auditlog.dto.projection.AuditLogProjection
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

object AuditLogMapper {

    fun from(projection: AuditLogProjection): AuditLogResponseDTO =
        AuditLogResponseDTO(
            userName = projection.getUserName(),
            actionName = projection.getActionName(),
            startTime = projection.getStartTime().toLocalDateTime(),
            endTime = projection.getEndTime().toLocalDateTime(),
            serviceName = projection.getServiceName(),
            siteName = projection.getSiteName(),
            errorMessage = projection.getErrorMessage(),
            ipAddress = projection.getIpAddress(),
            metadata = projection.getMetadata(),
            methodHash = projection.getMethodHash(),
            request = projection.getRequest(),
            resource = projection.getResource(),
            response = projection.getResponse(),
            source = projection.getSource(),
            status = projection.getStatus(),
            timestamp = projection.getTimestamp(),
            traceId = projection.getTraceId()
        )

    fun fromList(projections: List<AuditLogProjection>): List<AuditLogResponseDTO> =
        projections.map { from(it) }

    private fun Long?.toLocalDateTime(): LocalDateTime? =
        this?.let {
            LocalDateTime.ofInstant(
                Instant.ofEpochMilli(it),
                ZoneId.systemDefault()
            )
        }

}