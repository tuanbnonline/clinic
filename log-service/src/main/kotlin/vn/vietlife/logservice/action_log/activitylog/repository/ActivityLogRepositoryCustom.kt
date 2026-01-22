package vn.vietlife.logservice.action_log.activitylog.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import vn.vietlife.logservice.action_log.activitylog.dto.request.ActivityLogSearchRequest
import vn.vietlife.logservice.action_log.activitylog.dto.response.ListActivityLogResponseDTO

interface ActivityLogRepositoryCustom {

    fun searchActivityLog(
        searchParam: ActivityLogSearchRequest,
        pageable: Pageable
    ): Page<ListActivityLogResponseDTO>

    fun searchAllActivityLog(
        searchParam: ActivityLogSearchRequest
    ): List<ListActivityLogResponseDTO>

    fun streamAllActivityLog(
        searchParam: ActivityLogSearchRequest,
        pageSize: Int = 1000
    ): Sequence<ListActivityLogResponseDTO>

}