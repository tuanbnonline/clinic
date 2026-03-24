package vn.vietlife.paraclinicalservice.lab.history.repository

import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class HistoryTestResultRepositoryCustomImpl: HistoryTestResultRepositoryCustom {

    override fun buildExportSql(
        registerId: UUID,
        searchKeyword: String?,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
            srh.register_order_number AS registerOrderNumber,
            ro.created_at AS orderAt,
            s.name AS serviceName,
            sp.parameter_name AS parameterName,
            rstr.result_value AS resultValue,
            rstr.unit AS unit,
            rstr.type_data AS typeData,
            rstr.reference_range AS referenceRange,
            rstr.abnormal_flag AS abnormalFlag,
            srh.signed_at AS signedAt,
            srh.id AS serviceResultHeaderId

        FROM hms.service_result_header srh

        JOIN hms.register_order ro 
            ON srh.register_order_id = ro.id 
            AND ro.is_deleted = FALSE 
            AND ro.is_active = TRUE

        JOIN hms.register_service rs 
            ON rs.register_order_id = srh.register_order_id 
            AND rs.is_deleted = FALSE 
            AND rs.is_active = TRUE

        JOIN hms.register r 
            ON r.id = rs.register_id 
            AND r.is_deleted = FALSE 
            AND r.is_active = TRUE

        JOIN system.sys_service_group sg 
            ON rs.service_group_id = sg.id 
            AND sg.is_deleted = FALSE 
            AND sg.is_active = TRUE

        JOIN system.sys_service s 
            ON rs.service_id = s.id 
            AND s.is_deleted = FALSE 
            AND s.is_active = TRUE

        JOIN hms.routine_service_test_result rstr 
            ON srh.id = rstr.result_header_id 
            AND rstr.is_deleted = FALSE 
            AND rstr.is_active = TRUE

        LEFT JOIN system.service_parameter sp 
            ON rstr.parameter_id = sp.id 
            AND sp.is_deleted = FALSE 
            AND sp.is_active = TRUE

        WHERE srh.is_deleted = FALSE 
        AND srh.is_active = TRUE
        AND rstr.result_value IS NOT NULL
        AND srh.status = 'COMPLETE'
        """
        )

        if (registerId != null) {
            sql.append(" AND r.id = ? ")
            params.add(registerId)
        }

        if (!searchKeyword.isNullOrBlank() && searchKeyword != "null") {
            sql.append(
                """
            AND (
                unaccent(lower(s.name)) LIKE unaccent(lower(?))
                OR unaccent(lower(sp.parameter_name)) LIKE unaccent(lower(?))
            )
            """.trimIndent()
            )
            val keyword = "%${searchKeyword.trim()}%"
            params.add(keyword)
            params.add(keyword)
        }

        sql.append(" ORDER BY srh.created_at DESC ")

        return sql.toString()

    }

}