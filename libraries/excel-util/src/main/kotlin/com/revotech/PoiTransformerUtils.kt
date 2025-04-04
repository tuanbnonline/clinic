package com.revotech

import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.Workbook

class PoiTransformerUtils {
    companion object {
        fun fixMergeError(workbook: Workbook) {
            try {
                //Get all the merged regions. And reset the cell style
                for (t in 0 until workbook.numberOfSheets) {
                    val sheet = workbook.getSheetAt(t)
                    val sheetMergeCount = sheet.numMergedRegions
                    for (cc in 0 until sheetMergeCount) {
                        val region = sheet.getMergedRegion(cc)
                        var symbol = false
                        var ccs: CellStyle? = null
                        for (i in region.firstRow..region.lastRow) {
                            val row = sheet.getRow(i) ?: continue
                            for (j in region.firstColumn..region.lastColumn) {
                                val cell = row.getCell(j) ?: continue
                                if (symbol) {
                                    val style = workbook.createCellStyle()
                                    style.cloneStyleFrom(ccs)
                                    ccs = style
                                    cell.cellStyle = style
                                    continue
                                }
                                ccs = cell.cellStyle
                                if (ccs != null) {
                                    val borderLeft = ccs.borderLeft
                                    val borderTop = ccs.borderTop
                                    if (i == region.firstRow && j == region.firstColumn && borderLeft != BorderStyle.NONE && borderTop != BorderStyle.NONE) {
                                        symbol = true
                                    }
                                }
                                //                            adjustRowHeightMergedCells((XSSFCell) cell);
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
            }
        }
    }
}