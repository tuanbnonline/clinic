package vn.vietlife.service

import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Service
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import java.sql.ResultSet

@Service
class JdbcExcelExportService(
    private val jdbcStreamingService: JdbcStreamingService
) {

    fun <T> export(
        response: HttpServletResponse,
        templatePath: String,
        sheetName: String,
        fileName: String,
        sql: String,
        params: List<Any>,
        mapper: (Int, ResultSet) -> T,
        batchSize: Int = MAX_PAGE_SIZE_EXPORT
    ) {
        val templateStream = FileUtils.loadExcelTemplate(templatePath)

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(response, fileName)

        templateStream.use { template ->
            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                sheetName
            )

            val buffer = mutableListOf<T>()

            try {
                jdbcStreamingService.streamQuery(
                    sql = sql,
                    fetchSize = batchSize,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = mapper
                ) { row ->
                    buffer.add(row)

                    if (buffer.size >= batchSize) {
                        ctx.fillRowsGeneric(buffer)
                        buffer.clear()
                    }
                }

                if (buffer.isNotEmpty()) {
                    ctx.fillRowsGeneric(buffer)
                }

            } finally {
                ctx.finish()
            }
        }
    }
}