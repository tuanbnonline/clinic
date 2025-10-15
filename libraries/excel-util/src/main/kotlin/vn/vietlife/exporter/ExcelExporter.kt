package vn.vietlife.exporter


import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.jxls.builder.JxlsStreaming
import org.jxls.common.NeedsPublicContext
import org.jxls.expression.ExpressionEvaluatorFactoryJexlImpl
import org.jxls.expression.JxlsJexlPermissions
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import vn.vietlife.ANeedsPublicContext
import vn.vietlife.DateUtils
import vn.vietlife.PoiTransformerUtils
import vn.vietlife.StringUtils
import java.io.*
import java.lang.reflect.Field
import java.util.*

class ExcelExporter {
    companion object {
        fun exportExcel(
            template: String,
            data: MutableMap<String, Any?>,
            streaming: JxlsStreaming = JxlsStreaming.STREAMING_OFF,
            functions: MutableList<ANeedsPublicContext> = mutableListOf(),
        ): ByteArray {
            val templateResource: Resource = ClassPathResource("jxls/$template")
            functions.forEach {
                data[it.functionName ?: it.javaClass.simpleName] = it
            }
            DateUtils().also {
                functions.add(it)
                data[it.functionName] = it
            }
            StringUtils().also {
                functions.add(it)
                data[it.functionName] = it
            }
            return renderTemplate(templateResource.inputStream, data, functions, streaming)
        }

        @Throws(IOException::class)
        fun renderTemplate(
            inputStream: InputStream?,
            data: MutableMap<String, Any?>,
            functions: List<NeedsPublicContext?> = emptyList<NeedsPublicContext>(),
            streaming: JxlsStreaming,
        ): ByteArray {
            val builder: JxlsPoiTemplateFillerBuilder = JxlsPoiTemplateFillerBuilder.newInstance()
            functions.forEach { builder.needsPublicContext(it) }
            return builder
                .withTemplate(inputStream)
                .withClearTemplateCells(true)
                .withRecalculateFormulasBeforeSaving(false)
                .withRecalculateFormulasOnOpening(true)
                .withIgnoreColumnProps(true)
                .withIgnoreRowProps(true)
                .withExpressionEvaluatorFactory(
                    ExpressionEvaluatorFactoryJexlImpl(
                        true,
                        false,
                        JxlsJexlPermissions.UNRESTRICTED
                    )
                )
                .withStreaming(streaming)
                .buildAndFill(data)
        }

        @Throws(IOException::class)
        fun exportExcelFixMerge(
            templateName: String,
            map: MutableMap<String, Any?>,
            streaming: JxlsStreaming = JxlsStreaming.STREAMING_OFF,
        ): ByteArray {
            val excelByte = exportExcel(templateName, map, streaming = streaming)
            val workbook: Workbook = XSSFWorkbook(ByteArrayInputStream(excelByte))
            PoiTransformerUtils.fixMergeError(workbook)
            val output = ByteArrayOutputStream()
            workbook.write(output)
            return output.toByteArray()
        }

        fun <T : Any> createGridByList(list: Iterable<T>, fields: Iterable<String>): List<List<Any?>> {
            if (list.none()) return emptyList() // Tránh xử lý nếu danh sách rỗng

            // Lấy danh sách fields từ object đầu tiên và cache lại để tránh tìm lại nhiều lần
            val fieldCache = getFieldCache(list.firstOrNull(), fields)

            fun instanceToList(instance: T): List<Any?> {
                return fields.map { field -> fieldCache[field]?.get(instance) }
            }
            return list.map { instanceToList(it) }
        }

        private fun getFieldCache(instance: Any?, fields: Iterable<String>): Map<String, Field> {
            if (instance == null) return emptyMap()
            val clazz = instance::class.java

            // Lấy tất cả các fields của class hiện tại và superclass (nếu có)
            val allFields = generateSequence(clazz) { it.superclass }
                .flatMap { it.declaredFields.asSequence() }
                .associateBy { it.name }

            // Chỉ lưu những fields được yêu cầu và thiết lập `isAccessible = true`
            return fields.mapNotNull { fieldName ->
                allFields[fieldName]?.apply { isAccessible = true }?.let { fieldName to it }
            }.toMap()
        }


    }


}