package com.revotech


import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.jxls.builder.JxlsStreaming
import org.jxls.common.NeedsPublicContext
import org.jxls.expression.ExpressionEvaluatorFactoryJexlImpl
import org.jxls.expression.JxlsJexlPermissions
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import java.io.*
import java.util.*

class ExcelUtils {
    companion object {
        fun exportExcel(
            template: String,
            data: MutableMap<String, Any?>,
            streaming: JxlsStreaming = JxlsStreaming.STREAMING_OFF
        ): ByteArray {
            val templateResource: Resource = ClassPathResource("jxls/$template")
            val functions: MutableList<NeedsPublicContext?> = mutableListOf()
            DateUtils().also {
                functions.add(it)
                data["DateUtils"] = it
            }
            StringUtils().also {
                functions.add(it)
                data["StringUtils"] = it
            }
            return renderTemplate(templateResource.inputStream, data, functions, streaming)
        }

        @Throws(IOException::class)
        fun renderTemplate(
            inputStream: InputStream?,
            data: MutableMap<String, Any?>,
            functions: List<NeedsPublicContext?> = emptyList<NeedsPublicContext>(),
            streaming: JxlsStreaming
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
            streaming: JxlsStreaming = JxlsStreaming.STREAMING_OFF
        ): ByteArray {
            val excelByte = exportExcel(templateName, map, streaming)
            val workbook: Workbook = XSSFWorkbook(ByteArrayInputStream(excelByte))
            PoiTransformerUtils.fixMergeError(workbook)
            val output = ByteArrayOutputStream()
            workbook.write(output)
            return output.toByteArray()
        }
    }


}