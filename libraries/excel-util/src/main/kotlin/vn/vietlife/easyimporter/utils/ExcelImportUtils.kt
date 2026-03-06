package vn.vietlife.easyimporter.utils

import com.alibaba.excel.enums.CellDataTypeEnum
import com.alibaba.excel.metadata.data.ReadCellData
import org.apache.poi.ss.usermodel.DateUtil
import vn.vietlife.easyimporter.dto.DateCellValue

fun getCellRawValue(cell: ReadCellData<*>?): Any? {
    if (cell == null) return null

    return when (cell.type) {
        CellDataTypeEnum.STRING -> cell.stringValue
        CellDataTypeEnum.NUMBER -> {
            val format = cell.dataFormatData?.format ?: "General"
            val formatIndex = cell.dataFormatData?.index?.toInt() ?: -1

            if (DateUtil.isADateFormat(formatIndex, format)) {
                DateCellValue(
                    date = DateUtil.getJavaDate(cell.numberValue.toDouble()),
                    formatIndex = formatIndex.toShort(),
                    format = format
                )
            } else {
                cell.numberValue
            }
        }

        CellDataTypeEnum.BOOLEAN -> cell.booleanValue
        CellDataTypeEnum.ERROR -> null
        else -> null
    }
}


