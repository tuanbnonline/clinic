package vn.vietlife.service

import jakarta.servlet.http.HttpServletResponse
import vn.vietlife.utils.mapper.ExportConfig
import vn.vietlife.utils.mapper.AnnotationExportMapper
import vn.vietlife.utils.mapper.ExportService

abstract class BaseExportService<S, T : Any>(
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService
) : ExportService<S> {

    abstract val clazz: Class<T>
    abstract val config: ExportConfig
    abstract fun buildSql(search: S): Pair<String, List<Any>>

    override fun exportJdbcStreamingCommon(
        searchModel: S,
        response: HttpServletResponse
    ) {

        val (sql, params) = buildSql(searchModel)

        jdbcStreamingService.checkHasData(sql, params)

        val mapper = AnnotationExportMapper(clazz)

        jdbcExcelExportService.export(
            response = response,
            templatePath = config.templatePath,
            sheetName = config.sheetName,
            fileName = config.fileName,
            sql = sql,
            params = params,
            mapper = mapper::map
        )
    }
}