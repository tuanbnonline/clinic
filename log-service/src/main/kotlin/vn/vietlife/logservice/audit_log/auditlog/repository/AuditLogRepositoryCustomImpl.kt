package vn.vietlife.logservice.audit_log.auditlog.repository

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import jakarta.persistence.Tuple
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import vn.vietlife.logservice.audit_log.auditlog.dto.request.AuditLogSearchRequest
import vn.vietlife.logservice.audit_log.auditlog.dto.response.AuditLogListResponseDTO
import java.time.LocalTime
import java.time.ZoneId

@Repository
class AuditLogRepositoryCustomImpl (
    @PersistenceContext
    private val entityManager: EntityManager
    ) : AuditLogRepositoryCustom {

    private val logger = LoggerFactory.getLogger(javaClass)

    private fun buildSearchAuditLogQuery(
        searchParam: AuditLogSearchRequest
    ): Triple<StringBuilder, StringBuilder, Map<String, Any>> {

        val sqlData = StringBuilder()
        val sqlCount = StringBuilder()
        val params = mutableMapOf<String, Any>()

        fun appendWhere(condition: String) {
            sqlData.append(condition)
            sqlCount.append(condition)
        }

        fun appendJoin(condition: String) {
            sqlData.append(condition)
            sqlCount.append(condition)
        }

        sqlCount.append("""SELECT COUNT(*) from log.audit_log """)

        sqlData.append(
            """
            select
                audit_log.id id,
                user_employee.full_name userName,
                audit_log.action actionName,
                audit_log.start_time startTime,
                audit_log.end_time endTime,
                audit_log.service_name serviceName,
                sys_site.full_name siteName,
                audit_log.error_message errorMessage,
                audit_log.ip_address ipAddress,
                audit_log.status status
            from log.audit_log
        """
        )

        appendJoin(
            """
            left join system.sys_user sys_user on sys_user.id = audit_log.user_id
            left join system.sys_employee user_employee on user_employee.id = sys_user.employee_id
            left join system.sys_site on sys_site.id = audit_log.site_id
        """
        )

        appendWhere(" WHERE 1 = 1 ")

        if (!searchParam.userName.isNullOrBlank() && searchParam.userName != "null") {
            appendWhere(" AND unaccent(user_employee.full_name) ILIKE unaccent(:userName)")
            params["userName"] = "%${searchParam.userName}%"
        }

        if (!searchParam.actionName.isNullOrBlank() && searchParam.actionName != "null") {
            appendWhere(" AND audit_log.action ILIKE :actionName")
            params["actionName"] = "%${searchParam.actionName}%"
        }

        if (searchParam.startTimeFrom != null) {
            appendWhere(" AND audit_log.start_time >= :startTimeFrom")
            params["startTimeFrom"] =
                searchParam.startTimeFrom!!
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
        }

        if (searchParam.startTimeTo != null) {
            appendWhere(" AND audit_log.start_time <= :startTimeTo")
            params["startTimeTo"] =
                searchParam.startTimeTo!!
                    .atTime(LocalTime.MAX)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
        }

        return Triple(sqlData, sqlCount, params)
    }

    override fun searchAuditLog(
        searchParam: AuditLogSearchRequest,
        pageable: Pageable
    ): Page<AuditLogListResponseDTO> {

        try {
            val (sqlData, sqlCount, params) =
                buildSearchAuditLogQuery(searchParam)

            val queryData = "$sqlData ORDER BY audit_log.start_time DESC NULLS LAST"

            val query = entityManager.createNativeQuery(queryData, Tuple::class.java)
            params.forEach(query::setParameter)

            query.firstResult = pageable.offset.toInt()
            query.maxResults = pageable.pageSize

            val content = query.resultList
                .map { it as Tuple }
                .map { AuditLogListResponseDTO.from(it) }

            val countQuery =
                entityManager.createNativeQuery(sqlCount.toString())
            params.forEach(countQuery::setParameter)

            val total =
                (countQuery.singleResult as Number).toLong()

            return PageImpl(content, pageable, total)

        } catch (ex: Exception) {
            logger.error(
                "DB error when searching audit log, param={}, pageable={}",
                searchParam,
                pageable,
                ex
            )
            throw RuntimeException("Tìm kiếm nhật ký kiểm toán thất bại: ",ex)
        }
    }

    override fun searchAllAuditLog(
        searchParam: AuditLogSearchRequest
    ): List<AuditLogListResponseDTO> {

        try {
            val (sqlData, _, params) =
                buildSearchAuditLogQuery(searchParam)

            val queryData = "$sqlData ORDER BY audit_log.start_time DESC NULLS LAST"

            val query = entityManager.createNativeQuery(queryData, Tuple::class.java)
            params.forEach(query::setParameter)

            return query.resultList
                .map { it as Tuple }
                .map { AuditLogListResponseDTO.from(it) }

        } catch (ex: Exception) {
            logger.error(
                "DB error when searchAll audit log, param={}",
                searchParam,
                ex
            )
            throw RuntimeException("Tìm kiếm tất cả nhật ký kiểm toán thất bại: ",ex)
        }
    }

    override fun streamAllAuditLog(
        searchParam: AuditLogSearchRequest,
        pageSize: Int
    ): Sequence<AuditLogListResponseDTO> = sequence {

        var page = 0
        val maxPage = 100_000

        while (true) {

            if (page > maxPage) {
                logger.warn(
                    "Export audit log exceeded max page limit, param={}, page={}, pageSize={}",
                    searchParam,
                    page,
                    pageSize
                )
                throw IllegalStateException(
                    "Xuất dữ liệu vượt quá gới hạn cho phép: page=$page, pageSize=$pageSize"
                )
            }
            val pageable = PageRequest.of(page, pageSize)
            val result = searchAuditLog(searchParam, pageable)

            if (result.content.isEmpty()) break

            result.content.forEach { yield(it) }

            if (!result.hasNext()) break
            page++
        }
    }

}