package vn.vietlife.easyimporter.converters

import com.alibaba.excel.converters.Converter
import com.alibaba.excel.converters.WriteConverterContext
import com.alibaba.excel.enums.CellDataTypeEnum
import com.alibaba.excel.metadata.data.WriteCellData
import org.apache.poi.ss.usermodel.DateUtil
import vn.vietlife.easyimporter.DateCellValue

class DateCellValueConverter : Converter<DateCellValue> {

    override fun supportJavaTypeKey(): Class<DateCellValue> = DateCellValue::class.java

    override fun supportExcelTypeKey(): CellDataTypeEnum = CellDataTypeEnum.NUMBER

    override fun convertToExcelData(
        context: WriteConverterContext<DateCellValue>,
    ): WriteCellData<*> {
        val value = context.value
        val numericValue = DateUtil.getExcelDate(value.date, false)

        val cellData = WriteCellData<DateCellValue>(numericValue.toBigDecimal())
        cellData.type = CellDataTypeEnum.NUMBER
        return cellData
    }
}