package vn.vietlife.utils.mapper

import jakarta.servlet.http.HttpServletResponse

interface ExportService<S> {
    fun exportJdbcStreamingCommon(
        searchModel: S,
        response: HttpServletResponse
    )
}