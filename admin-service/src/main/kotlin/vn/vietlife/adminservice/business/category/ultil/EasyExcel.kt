package vn.vietlife.adminservice.business.category.ultil

import com.alibaba.excel.EasyExcel
import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.read.listener.ReadListener
import org.slf4j.LoggerFactory
import vn.vietlife.adminservice.business.category.dto.import.StoragePeriodBeginningDTO
import java.io.ByteArrayOutputStream
import java.io.InputStream

object EasyExcel {

    private val logger = LoggerFactory.getLogger(this::class.java)

    fun writeExcelFromTemplate(templateStream: InputStream?,
                               list: List<StoragePeriodBeginningDTO>): ByteArray? {

        if(templateStream == null || list.isEmpty()) return null

        val outputStream = ByteArrayOutputStream()

        try {
            EasyExcel.write(outputStream, StoragePeriodBeginningDTO::class.java)
                .withTemplate(templateStream)
                .sheet("Sheet1")
                .doFill(list)
        } catch (ex: Exception) {
            logger.error("EasyExcel.writeExcelFromTemplate Failed to write Excel template: ${ex.message}")
            throw RuntimeException("Không ghi được file Excel từ mẫu")
        }

        return outputStream.toByteArray()
    }

    fun readExcelFromTemplate(templateStream: InputStream): List<StoragePeriodBeginningDTO> {
        val list = mutableListOf<StoragePeriodBeginningDTO>()

        try {
            EasyExcel.read(templateStream, StoragePeriodBeginningDTO::class.java,
                object : ReadListener<StoragePeriodBeginningDTO> {

                    override fun invoke(data: StoragePeriodBeginningDTO, context: AnalysisContext) {
                        list.add(data)
                    }

                    override fun doAfterAllAnalysed(context: AnalysisContext) {
                    }
                }
            ).sheet(0).doRead()

        } catch (ex: Exception) {
            logger.error("EasyExcel.readExcelFromTemplate Failed to read Excel template: ${ex.message}")
            throw RuntimeException("Không đọc được file Excel từ mẫu")
        }
        return list
    }

}
