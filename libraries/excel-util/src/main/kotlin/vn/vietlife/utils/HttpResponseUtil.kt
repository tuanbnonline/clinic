package vn.vietlife.utils

import jakarta.servlet.http.HttpServletResponse
import java.net.URLEncoder

object HttpResponseUtil {

    fun prepareExcelDownload(
        response: HttpServletResponse,
        fileName: String
    ) {
        response.contentType =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        response.characterEncoding = "UTF-8"
        response.setHeader(
            "Content-Disposition",
            "attachment; filename=$fileName"
        )
    }

    fun prepareExcelDownloadWithUrlEncoding(
        response: HttpServletResponse,
        fileName: String
    ) {
        val encoded = URLEncoder.encode(fileName, "UTF-8")

        response.contentType =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        response.characterEncoding = "UTF-8"
        response.setHeader(
            "Content-Disposition",
            "attachment; filename*=UTF-8''$encoded"
        )
    }

    fun writeErrorResponse(
        response: HttpServletResponse,
        ex: Exception
    ) {
        response.reset()
        response.status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR
        response.contentType = "application/json"
        response.characterEncoding = "UTF-8"
        response.writer.write(
            """{"message":"Export failed","detail":"${ex.message}"}"""
        )
    }

}