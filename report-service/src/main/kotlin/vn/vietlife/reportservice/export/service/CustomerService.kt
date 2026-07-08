package vn.vietlife.reportservice.export.service

import org.springframework.transaction.annotation.Transactional
import jakarta.servlet.http.HttpServletResponse
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.jooq.DSLContext
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.export.ConditionQuery
import vn.vietlife.reportservice.export.DynamicQuery
import vn.vietlife.reportservice.export.SelectFieldSpec
import vn.vietlife.reportservice.utils.FormatUtils
import vn.vietlife.reportservice.utils.FormatUtils.DATE_FORMAT_DD_MM_YYYY
import java.io.FileNotFoundException

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class CustomerService(
    val dslContext: DSLContext,
    val jooqService: JooqService
) {
    fun getCfg(json: String): String {
        val resource = this::class.java.classLoader.getResourceAsStream(json)
            ?: throw FileNotFoundException(json + " not found")

        return resource.bufferedReader().use { it.readText() }
    }

    fun validateByCondition(conditions: MutableMap<String, ConditionQuery>) {
        val iterator = conditions.entries.iterator()
        while (iterator.hasNext()) {
            val condition = iterator.next().value
            if (condition.value == null
                || (
                        condition.type == null
                                && (condition.value as String).trim().isEmpty()
                        )
            )
                iterator.remove()
        }
    }

    fun exportExcel(dynamicQuery: DynamicQuery, response: HttpServletResponse) {
        validateByCondition(dynamicQuery.whereConditions!!)
        response.contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        response.setHeader("Content-Disposition", "attachment; filename=\"data.xlsx\"")
        SXSSFWorkbook(100).use { workbook ->
            val sheet = workbook.createSheet("Data")

            val selectFields = listOf(
                dynamicQuery.dim.selectFields.filter { it.isSelected == true } as List<SelectFieldSpec>,
                dynamicQuery.fact.funcFields.filter { it.isSelected == true } as List<SelectFieldSpec>
            ).flatten()

            val headers = selectFields.map { it.xslHeader }
            FormatUtils.formatHeaderRow(workbook, sheet, headers)

            headers.forEachIndexed { i, _ ->
                sheet.setColumnWidth(i, 5000)
            }

            val fieldAliases = selectFields.map { it.fieldAlias }
            var rowIndex = 1
            jooqService.buildQuery(dslContext, dynamicQuery).fetchLazy().use { cursor ->
                for (record in cursor) {
                    val row = sheet.createRow(rowIndex++)
                    fieldAliases.forEachIndexed { i, fieldAlias ->
                        val value = record.get(fieldAlias)
                        val cell = row.createCell(i).apply {
                            if (value != null)
                                setCellValue(value.toString())
                        }
                        FormatUtils.setCellValueWithDateDetection(workbook, cell, value, DATE_FORMAT_DD_MM_YYYY)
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
        validateByCondition(dynamicQuery.whereConditions!!)
        dynamicQuery.whereConditions.values.forEach {
            it.normalizeDate()
        }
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
