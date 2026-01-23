package vn.vietlife.logservice.audit_log.auditlog.controller

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.logservice.audit_log.auditlog.service.AuditLogService
import vn.vietlife.logservice.audit_log.auditlog.dto.request.AuditLogSearchRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/action-log/audit-log")
class AuditLogController(
    @Qualifier("auditLogServiceV2")
    val auditLogService: AuditLogService
) {

    @GetMapping()
    fun searchAuditLog(searchModel: AuditLogSearchRequest, pageable: Pageable) =
        BaseResponse(auditLogService.searchAuditLog(searchModel, pageable))

    @GetMapping("/{id}")
    fun getAuditLogById(@PathVariable id: UUID) = BaseResponse(auditLogService.getAuditLogById(id))


    @GetMapping("/export")
    fun export(searchModel: AuditLogSearchRequest): ByteArray? {
        return auditLogService.exportAuditLogStream(searchModel)
    }

}