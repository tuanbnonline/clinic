package vn.vietlife.logservice.action_log.activitylog.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.persistence.Tuple
import vn.vietlife.logservice.action_log.activitylog.enums.ActionType
import java.math.BigInteger
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ListActivityLogResponseDTO(
    val id: UUID? = null,
    val userName: String? = null,
    val actionName: String? = null,
    val startTime: LocalDateTime? = null,
    val endTime: LocalDateTime? = null,
    val serviceName: String? = null,
    val siteName: String? = null,
    val errorMessage: String? = null,
    val ipAddress: String? = null,
    val status: Int? = null,
) {
    companion object {

        private fun Any?.toLocalDateTime(): LocalDateTime? =
            when (this) {
                is Timestamp -> this.toLocalDateTime()

                is BigInteger -> LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(this.toLong()),
                    ZoneId.systemDefault()
                )

                is Long -> LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(this),
                    ZoneId.systemDefault()
                )

                else -> null
            }

        fun from(t: Tuple): ListActivityLogResponseDTO =
            ListActivityLogResponseDTO(
                id = t["id"] as UUID?,
                userName = t["userName"] as String?,
                actionName = ActionType.getLabel(t["actionName"] as String?),
                startTime = t["startTime"].toLocalDateTime(),
                endTime = t["endTime"].toLocalDateTime(),
                serviceName = t["serviceName"] as String?,
                siteName = t["siteName"] as String?,
                errorMessage = t["errorMessage"] as String?,
                ipAddress = t["ipAddress"] as String?,
                status = t["status"] as Int?,
            )
    }
}