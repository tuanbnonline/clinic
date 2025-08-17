package vn.vld.business

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.jooq.DSLContext
import org.springframework.core.io.ClassPathResource
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class CustomerService(
    val dslContext: DSLContext,
    val jooqService: JooqService
) {
    fun getCfg(): String {
        return ClassPathResource("customer.cfg.json").file.readText();
    }

    fun exportExcel(dynamicQuery: DynamicQuery, response: HttpServletResponse) {
        response.contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        response.setHeader("Content-Disposition", "attachment; filename=\"data.xlsx\"")
        SXSSFWorkbook(100).use { workbook ->
            val sheet = workbook.createSheet("Data")

            val selectFields = listOf(
                dynamicQuery.dim?.selectFields?.filter { it.isSelected == true } as List<SelectField>,
                dynamicQuery.fact?.funcFields?.filter { it.isSelected == true } as List<SelectField>
            ).flatten()

            val headers = selectFields.map { it.name }


            val sheetHeader = sheet.createRow(0)
            headers.forEachIndexed { i, header ->
                sheetHeader.createCell(i).setCellValue(header)
            }

            val aliasFields = selectFields.map { "${it.tableAlias}.${it.column}" }
            var rowIndex = 1
            jooqService.buildQuery(dslContext, dynamicQuery).fetchLazy().use { cursor ->
                for (record in cursor) {
                    val row = sheet.createRow(rowIndex++)
                    aliasFields.forEachIndexed { i, alias ->
                        row.createCell(i).setCellValue(record.get(alias).toString())
                    }
                }
            }
            response.outputStream.use { os ->
                workbook.write(os) // ghi thẳng vào response
            }
        }

    }

    fun findAll(dynamicQuery: DynamicQuery, pageable: Pageable):
            Page<Map<String, Any?>> {
        val baseQuery = jooqService.buildQuery(dslContext, dynamicQuery)
        val totalCount = dslContext
            .selectCount()
            .from(baseQuery)
            .fetchOne(0, Long::class.java)
        val content = baseQuery.limit(pageable.pageSize)
            .offset(pageable.offset.toInt())
            .fetchMaps()

        return PageImpl(content, PageRequest.of(pageable.pageNumber, pageable.pageSize), totalCount!!)
    }


}
