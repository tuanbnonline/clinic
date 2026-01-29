package vn.vietlife.logservice.action_log.activitylog.repository

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import jakarta.persistence.Tuple
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import vn.vietlife.logservice.action_log.activitylog.dto.request.ActivityLogSearchRequest
import vn.vietlife.logservice.action_log.activitylog.dto.response.ListActivityLogResponseDTO
import java.time.LocalTime
import java.time.ZoneId

@Repository
class ActivityLogRepositoryCustomImpl (
    @PersistenceContext
    private val entityManager: EntityManager
    ) : ActivityLogRepositoryCustom {

    private val logger = LoggerFactory.getLogger(javaClass)

    private fun buildSearchActivityLogQuery(
        searchParam: ActivityLogSearchRequest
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

        sqlCount.append("""SELECT COUNT(*) from log.action_log """)

        sqlData.append(
            """
            select
                action_log.id id,
                user_employee.full_name userName,
                action_log.action actionName,
                action_log.start_time startTime,
                action_log.end_time endTime,
                action_log.service_name serviceName,
                sys_site.full_name siteName,
                action_log.error_message errorMessage,
                action_log.ip_address ipAddress,
                action_log.status status
            from log.action_log
        """
        )

        appendJoin(
            """
            left join system.sys_user sys_user on sys_user.id = action_log.user_id
            left join system.sys_employee user_employee on user_employee.id = sys_user.employee_id
            left join system.sys_site on sys_site.id = action_log.site_id
        """
        )

        appendWhere(" WHERE 1 = 1 ")

        if (!searchParam.userName.isNullOrBlank() && searchParam.userName != "null") {
            appendWhere(" AND unaccent(user_employee.full_name) ILIKE unaccent(:userName)")
            params["userName"] = "%${searchParam.userName}%"
        }

        if (!searchParam.actionName.isNullOrBlank() && searchParam.actionName != "null") {
            appendWhere(" AND action_log.action ILIKE :actionName")
            params["actionName"] = "%${searchParam.actionName}%"
        }

        if (searchParam.startTimeFrom != null) {
            appendWhere(" AND action_log.start_time >= :startTimeFrom")
            params["startTimeFrom"] =
                searchParam.startTimeFrom!!
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
        }

        if (searchParam.startTimeTo != null) {
            appendWhere(" AND action_log.start_time <= :startTimeTo")
            params["startTimeTo"] =
                searchParam.startTimeTo!!
                    .atTime(LocalTime.MAX)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
        }

        return Triple(sqlData, sqlCount, params)
    }

    override fun searchActivityLog(
        searchParam: ActivityLogSearchRequest,
        pageable: Pageable
    ): Page<ListActivityLogResponseDTO> {

        try {
            val (sqlData, sqlCount, params) =
                buildSearchActivityLogQuery(searchParam)

            val queryData = "$sqlData ORDER BY action_log.start_time DESC NULLS LAST"

            val query = entityManager.createNativeQuery(queryData, Tuple::class.java)
            params.forEach(query::setParameter)

            query.firstResult = pageable.offset.toInt()
            query.maxResults = pageable.pageSize

            val content = query.resultList
                .map { it as Tuple }
                .map { ListActivityLogResponseDTO.from(it) }

            val countQuery =
                entityManager.createNativeQuery(sqlCount.toString())
            params.forEach(countQuery::setParameter)

            val total =
                (countQuery.singleResult as Number).toLong()

            return PageImpl(content, pageable, total)

        } catch (ex: Exception) {
            logger.error(
                "DB error when searching activity log, param={}, pageable={}",
                searchParam,
                pageable,
                ex
            )
            throw RuntimeException("Tìm kiếm nhật ký hoạt động thất bại", ex)
        }
    }

    override fun searchAllActivityLog(
        searchParam: ActivityLogSearchRequest
    ): List<ListActivityLogResponseDTO> {

        try {
            val (sqlData, _, params) =
                buildSearchActivityLogQuery(searchParam)

            val queryData = "$sqlData ORDER BY action_log.start_time DESC NULLS LAST"

            val query = entityManager.createNativeQuery(queryData, Tuple::class.java)
            params.forEach(query::setParameter)

            return query.resultList
                .map { it as Tuple }
                .map { ListActivityLogResponseDTO.from(it) }

        } catch (ex: Exception) {
            logger.error(
                "DB error when searchAll activity log, param={}",
                searchParam,
                ex
            )
            throw RuntimeException("Tìm kiếm tất cả nhật ký hoạt động thất bại", ex)
        }
    }

    override fun streamAllActivityLog(
        searchParam: ActivityLogSearchRequest,
        pageSize: Int
    ): Sequence<ListActivityLogResponseDTO> = sequence {

        var page = 0
        val maxPage = 100_000

        while (true) {

            if (page > maxPage) {
                logger.warn(
                    "Export activity log exceeded max page limit, param={}, page={}, pageSize={}",
                    searchParam,
                    page,
                    pageSize
                )
                throw IllegalStateException(
                    "Xuất dữ liệu vượt quá gới hạn cho phép: page=$page, pageSize=$pageSize"
                )
            }
            val pageable = PageRequest.of(page, pageSize)
            val result = searchActivityLog(searchParam, pageable)

            if (result.content.isEmpty()) break

            result.content.forEach { yield(it) }

            if (!result.hasNext()) break
            page++
        }
    }


}