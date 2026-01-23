package vn.vietlife.logservice.audit_log.auditlog.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import vn.vietlife.logservice.audit_log.auditlog.dto.request.AuditLogSearchRequest
import vn.vietlife.logservice.audit_log.auditlog.dto.response.AuditLogListResponseDTO

@Repository
interface AuditLogRepositoryCustom {

    fun searchAuditLog(
        searchParam: AuditLogSearchRequest,
        pageable: Pageable
    ): Page<AuditLogListResponseDTO>

    fun searchAllAuditLog(
        searchParam: AuditLogSearchRequest
    ): List<AuditLogListResponseDTO>

    fun streamAllAuditLog(
        searchParam: AuditLogSearchRequest,
        pageSize: Int = 1000
    ): Sequence<AuditLogListResponseDTO>

}