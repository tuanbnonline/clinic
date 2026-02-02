package vn.vietlife.importer.jxls.reader

import jakarta.validation.ConstraintViolation
import jakarta.validation.Path
import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellReference
import org.springframework.util.CollectionUtils
import vn.vietlife.ExcelHelpers
import java.util.*
import java.util.regex.Pattern

class ErrorImportResponse(

    var row: String? = null,
    var col: String? = null,
    var message: String? = null,
    var errType: ErrorImportType? = null,
    private var additionalMessages: List<String>? = null,
) {

    constructor(message: String, ex: Exception) : this() {
        setCell(message)
        setErrorImport(ex)
        additionalMessages = null
    }

    companion object {
        fun setAllCellImportErrorMessage(
            errList: List<ErrorImportResponse>,
            sheet: Sheet,
            mapHeader: Map<String, HeaderNameCoordinates?>,
        ) {
            errList.filter { it.message?.isNotBlank() == true }
                .forEach { er: ErrorImportResponse ->
                    val cr = CellReference(er.getCell())
                    val row = cr.row
                    val col = cr.col.toInt()
                    val cell = sheet.getRow(row).getCell(col, Row.MissingCellPolicy.RETURN_NULL_AND_BLANK)
                    sheet.getRow(row).height = ((-1).toShort())
                    cell.removeHyperlink()
                    val temp: HeaderNameCoordinates? = mapHeader.values
                        .filter { e -> e?.col == col }.firstOrNull { e -> e?.row == null || e.row == row }
                    val headerName = if (temp == null) "" else temp.headerName
                    cell.setCellValue(
                        java.lang.String.format(
                            "%s \n %s",
                            ExcelHelpers.getStringCellValue(cell, true),
                            er.subsMessage(headerName!!)
                        )
                    )
                    if (cell.cellType == CellType.FORMULA) cell.removeFormula()
                    cell.cellStyle = getStyle(cell)
                }
        }

        fun <T> setAllCellDataErrorMessage(
            errList: List<Set<ConstraintViolation<T>>>,
            sheet: Sheet, headerRow: Int,
            mapHeader: Map<String, HeaderNameCoordinates?>,
            offset: Int,
        ) {
            for (i in errList.indices) {
                val row = headerRow + i + 1 + offset
                val setConstraint: Iterator<ConstraintViolation<T>> = errList[i].stream().iterator()
                while (setConstraint.hasNext()) {
                    val constraint: ConstraintViolation<T> = setConstraint.next()
                    val fieldName =
                        findLastNonEmptyPathNode(
                            constraint.propertyPath
                        )?.name

                    val colFromMap: Int = mapHeader[fieldName]?.col!!
                    val rowFromMap: Int = mapHeader[fieldName]?.row!!
                    val cell =
                        sheet.getRow(rowFromMap ?: row).getCell(colFromMap, Row.MissingCellPolicy.RETURN_NULL_AND_BLANK)
                    sheet.getRow(rowFromMap ?: row).height = ((-1).toShort())
                    val headerName: String = mapHeader[fieldName]?.headerName!!

                    var canSetValue = true
                    val cellValue: String? = ExcelHelpers.getStringCellValue(cell, true)
                    if (!cellValue.isNullOrEmpty()) {
                        if (cellValue.contains(headerName)) canSetValue = false
                    }
                    if (canSetValue) {
                        val sb = cellValue + System.lineSeparator() +
                                getMsgValidate(constraint, headerName) + System.lineSeparator()
                        cell.setCellValue(sb)
                    }
                    if (cell.cellType == CellType.FORMULA && cell.cellFormula != null) cell.removeFormula()
                    cell.removeHyperlink()
                    cell.cellStyle = getStyle(cell)
                }
            }
        }

        fun setTopRightCellErrorMessage(workbook: Workbook, headerRow: Int, sheetIdx: Int) {
            val sheet = workbook.getSheetAt(sheetIdx)
            val row = sheet.getRow(headerRow)
            var cell = row.getCell(row.lastCellNum.toInt(), Row.MissingCellPolicy.RETURN_NULL_AND_BLANK)
            if (cell == null) {
                cell = row.createCell(row.lastCellNum.toInt())
            }
            cell!!.setCellValue("Cấu trúc file không hợp lệ. Vui lòng tải file mẫu trên hệ thống")
            val style: CellStyle = ExcelHelpers.createErrorStyle(sheet)
            cell.cellStyle = style
            sheet.autoSizeColumn(cell.columnIndex)
        }

        private fun getStyle(cell: Cell): CellStyle {
            val workbook = cell.sheet.workbook
            val curStyle = cell.cellStyle
            val curFont = workbook.getFontAt(curStyle.fontIndex)

            val style = workbook.createCellStyle()
            val fontStyle = workbook.createFont()

            fontStyle.fontName = curFont.fontName
            fontStyle.underline = curFont.underline
            fontStyle.fontHeight = curFont.fontHeight
            fontStyle.bold = curFont.bold
            fontStyle.italic = curFont.italic
            fontStyle.color = Font.COLOR_RED

            style.fillPattern = FillPatternType.SOLID_FOREGROUND
            style.borderBottom = BorderStyle.THIN
            style.borderRight = BorderStyle.THIN
            style.fillForegroundColor = IndexedColors.LIGHT_YELLOW.getIndex()
            style.wrapText = curStyle.wrapText
            style.verticalAlignment = curStyle.verticalAlignment
            style.alignment = HorizontalAlignment.LEFT
            style.locked = curStyle.locked
            style.setFont(fontStyle)

            return style
        }

        private fun <T> getMsgValidate(violation: ConstraintViolation<T>, fieldName: String): String {
            var message: String = violation.getMessage()
            val constraintName = violation.constraintDescriptor.annotation.annotationClass.simpleName

            val attr: Map<String?, Any?>
            when (Objects.requireNonNull<String>(constraintName)) {
                "NotBlank", "NotNull" -> message =
                    "Dữ liệu $fieldName bắt buộc nhập"

                "Size" -> {
                    attr = violation.getConstraintDescriptor().getAttributes()
                    if (!CollectionUtils.isEmpty(attr)) {
                        val min = attr["min"] as Int
                        val max = attr["max"] as Int
                        message = if (min == 0) {
                            "Dữ liệu $fieldName không được vượt quá $max ký tự"
                        } else {
                            "Dữ liệu $fieldName chứa ít nhất $min ký tự và nhiều nhất $max ký tự"
                        }
                    }
                }

                "Max" -> {
                    attr = violation.getConstraintDescriptor().getAttributes()
                    if (!CollectionUtils.isEmpty(attr)) {
                        val max = attr["value"] as Long
                        message = "Dữ liệu $fieldName không được vượt quá $max ký tự"
                    }
                }

                "Min" -> {
                    attr = violation.getConstraintDescriptor().getAttributes()
                    if (!CollectionUtils.isEmpty(attr)) {
                        val min = attr["value"] as Long
                        message = "Dữ liệu $fieldName chứa ít nhất $min ký tự"
                    }
                }

//                "Pattern" -> message =
//                    java.lang.String.format(I18n.getMessage("msg.common.validate.type.invalid"), fieldName)

                "Digits" -> {
                    attr = violation.getConstraintDescriptor().getAttributes()
                    if (!CollectionUtils.isEmpty(attr)) {
                        val digits = attr["integer"] as Int
                        message = "Dữ liệu $fieldName không được vượt quá $digits ký tự"
                    }
                }

                "NumberLength", "NumberRoundLength" -> {
                    attr = violation.getConstraintDescriptor().getAttributes()
                    if (!CollectionUtils.isEmpty(attr)) {
                        val max = attr["max"] as Int
                        message = "Dữ liệu $fieldName không được vượt quá $max ký tự"
                    }
                }

                "UnitNameExist", "ContractorExist", "SuccessContractorExist" -> message =
                    "Dữ liệu $fieldName không tồn tại"

                "BidInfoNameExist" -> message = "Dữ liệu $fieldName đã tồn tại"
                "Positive" -> message = "Dữ liệu $fieldName định dạng số thực dương"
                "DateFormat" -> message = "Dữ liệu $fieldName định dạng Ngày tháng năm"
            }
            return message
        }

        fun createHeader(headerName: List<String?>, rowIndex: Int, workbook: Workbook, sheetIndex: Int) {
            val sheet = workbook.getSheetAt(sheetIndex)
            val numRows = sheet.physicalNumberOfRows
            for (rowNum in rowIndex..<numRows) {
                val currentRow = sheet.getRow(rowNum)
                if (currentRow != null) {
                    val firstCell = currentRow.getCell(0)
                    if (firstCell != null) {
                        val cellValue: String = ExcelHelpers.getStringCellValue(firstCell, false)
                        if (headerName.contains(cellValue)) {
                            for (cellNum in 0..<currentRow.lastCellNum) {
                                val currentCell = currentRow.getCell(cellNum)
                                if (currentCell != null) {
                                    val cellStyle: CellStyle = ExcelHelpers.createStyleForHeader(currentCell)
                                    currentCell.cellStyle = cellStyle
                                }
                            }
                        }
                    }
                }
            }
        }


        private fun findLastNonEmptyPathNode(path: Path): Path.Node? {
            val list = mutableListOf<Path.Node>()
            for (value in path) {
                list.add(value)
            }
            list.reverse()
            for (node in list) {
                if (node.name.isNotEmpty()) {
                    return node
                }
            }
            return null
        }
    }


    private fun setErrorImport(ex: Exception) {
        val patternError = Pattern.compile(
            "^Error converting from '(\\w+)' to '(?<des>\\w+)'" +
                    "|" +
                    "^No value specified for '(?<type>\\w+)'" +
                    "|" +
                    "^For input string: (?<date>.*)"
        )

        if (ex.message != null) {
            val matcher = patternError.matcher(ex.message!!)
            if (matcher.find()) {
                val desDataType = matcher.group("des")
                val type = matcher.group("type")
                val dateType = matcher.group("date")

                if (type != null && !type.isBlank()) {
                    this.message = "Dữ liệu <Tên cột> bắt buộc nhập"
                } else if (dateType != null && dateType.isNotBlank()) {
                    this.message = "Dữ liệu <Tên cột> định dạng ngày tháng"
                } else if (desDataType != null) {
                    this.message = "Dữ liệu <Tên cột> định dạng " + DataType.getVnDataType(desDataType)
                }
            } else {
                println(ex.message)
            }
        }
    }

    fun getCell(): String {
        return col + row
    }

    fun setCell(message: String) {
        val patternCell = Pattern.compile("^Can't read cell (?<col>[A-Z]+)(?<row>\\d+) on")
        val matcher = patternCell.matcher(message)
        if (matcher.find()) {
            this.col = matcher.group("col")
            this.row = matcher.group("row")
        } else throw RuntimeException("Không tìm thấy ô khớp")
    }

    private fun subsMessage(colName: String): String {
        return message!!.replace("<Tên cột>", colName)
    }


}