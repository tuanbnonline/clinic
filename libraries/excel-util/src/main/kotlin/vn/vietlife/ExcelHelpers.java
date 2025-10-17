package vn.vietlife;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFCreationHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;

public class ExcelHelpers {
    private static final Logger logger = LoggerFactory.getLogger(ExcelHelpers.class);
    private static final String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    public static boolean hasExcelFormat(MultipartFile file) {
        return TYPE.equals(file.getContentType());
    }

    public static boolean rowsAreEqual(Row template, Row input) {
        if (input == null || template.getLastCellNum() < input.getLastCellNum()) return false;
        int equalCount = 0;
        for (int i = 0; i < template.getLastCellNum(); i++) {
            Cell c1 = template.getCell(i);
            Cell c2 = input.getCell(i);

            String s1 = getStringCellValue(c1, false);
            String s2 = getStringCellValue(c2, false);

            if (s1 != null && s1.equals(s2)) {
                equalCount++;
            }
        }

        return equalCount == template.getLastCellNum();
    }

    public static String getStringCellValue(Cell cell, boolean isError) {
        try {
            if (cell == null) {
                return "";
            } else if (CellType.BLANK == cell.getCellType()) {
                return "";
            } else if (CellType.BOOLEAN == cell.getCellType()) {
                return cell.getBooleanCellValue() + "";
            } else if (CellType.ERROR == cell.getCellType()) {
                return null;
            } else if (CellType.FORMULA == cell.getCellType()) {
                switch (cell.getCachedFormulaResultType()) {
                    case BOOLEAN:
                        return cell.getBooleanCellValue() + "";
                    case NUMERIC:
                        if (isError) {
                            double numericValue = cell.getNumericCellValue();
                            BigDecimal bigDecimalValue = BigDecimal.valueOf(numericValue);
                            return bigDecimalValue.toPlainString();
                        }
                        return String.format("%.0f", cell.getNumericCellValue());
                    case STRING:
                        return cell.getStringCellValue().trim();
                }
            } else if (CellType.NUMERIC == cell.getCellType()) {
                if (DateUtil.isCellDateFormatted(cell)) {
//                    return DateUtils.Companion.formatDate(cell.getDateCellValue());
                } else {
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (int) numericValue) {
                        return Integer.toString((int) numericValue);
                    }
                    if (isError) {
                        BigDecimal bigDecimalValue = BigDecimal.valueOf(numericValue);
                        return bigDecimalValue.toPlainString();
                    }
                    return String.format("%.2f", cell.getNumericCellValue());
                }
            } else if (CellType.STRING == cell.getCellType()) {
                return cell.getStringCellValue().trim();
            }
        } catch (Exception e) {
            logger.error("Error when cast value to String", e);
        }
        return "";
    }

    public static void autoSizeColumns(Sheet sheet) {
        if (sheet.getPhysicalNumberOfRows() > 0) {
            Row row = sheet.getRow(sheet.getFirstRowNum());
            Iterator<Cell> cellIterator = row.cellIterator();
            while (cellIterator.hasNext()) {
                Cell cell = cellIterator.next();
                int columnIndex = cell.getColumnIndex();
                sheet.autoSizeColumn(columnIndex);
            }
        }
    }

    public static CellStyle createErrorStyle(Sheet sheet) {

        Font font = sheet.getWorkbook().createFont();
        font.setFontName("Times New Roman");
        font.setBold(false);
        font.setFontHeightInPoints((short) 14);
        font.setColor(IndexedColors.RED.getIndex());

        CellStyle cellStyle = sheet.getWorkbook().createCellStyle();
        cellStyle.setFont(font);
        cellStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        return cellStyle;
    }

    public static CellStyle createStyleForHeader(Cell cell) {
        Workbook workbook = cell.getSheet().getWorkbook();
        CellStyle curStyle = cell.getCellStyle();

        CellStyle style = workbook.createCellStyle();
        Font fontStyle = workbook.createFont();

        fontStyle.setFontName("Times New Roman");
        fontStyle.setBold(true);
        fontStyle.setFontHeightInPoints((short) 11);

        style.cloneStyleFrom(curStyle);
        style.setVerticalAlignment(curStyle.getVerticalAlignment());
        style.setAlignment(curStyle.getAlignment());
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        style.setFont(fontStyle);
        style.setLocked(false);

        return style;
    }

    public static void importImage(Workbook workbook, Integer sheetIdx, Integer col1, Integer col2, Integer row1, Integer row2) throws IOException {
        InputStream imageInputStream = new ClassPathResource("image/PVNlogo.png").getInputStream();
//        FileInputStream is = new FileInputStream("FileFormat.png");
        byte[] bytes = IOUtils.toByteArray(imageInputStream);
        int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
        imageInputStream.close();
        XSSFCreationHelper helper = (XSSFCreationHelper) workbook.getCreationHelper();
        if (sheetIdx != null) {
            Sheet sheet = workbook.getSheetAt(sheetIdx);
            Drawing drawing = sheet.createDrawingPatriarch();
            //add a picture shape
            XSSFClientAnchor anchor = helper.createClientAnchor();
            if (col1 != null) anchor.setCol1(col1);
            if (row1 != null) anchor.setRow1(row1);
            if (col2 != null) anchor.setCol2(col2);
            if (row2 != null) anchor.setRow2(row2);
//            drawing.createPicture(anchor, pictureIdx);
            Picture pict = drawing.createPicture(anchor, pictureIdx);
            pict.resize();
        }

    }

    public static byte[] insertLogoPvn(Workbook workbook, Integer col1, Integer col2, Integer row1, Integer row2) throws IOException {
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            importImage(workbook, i, col1, col2, row1, row2);
        }
        // Create the drawing patriarch.  This is the top level container for all shapes.
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.write(output);
            workbook.close();
            return output.toByteArray();
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
        return null;
    }

    public static byte[] insertLogoPvnV2(Workbook workbook, List<String> sheetsNames, Integer col1, Integer col2, Integer row1, Integer row2) throws IOException {
        for (String sheetName : sheetsNames) {
            int sheetIndex = workbook.getSheetIndex(sheetName);
            if (sheetIndex != -1) {
                importImage(workbook, sheetIndex, col1, col2, row1, row2);
            }
        }

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.write(output);
            workbook.close();
            return output.toByteArray();
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
        return null;
    }

//    public static ByteArrayOutputStream groupSheet(ByteArrayOutputStream input, Integer startRow) throws IOException {
//        Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(input.toByteArray()));
//        for (MapGroupRow group : MapGroupRow.values()) {
//            startRow = groupRowByString(workbook, group.getFromRow(), group.getToRow(), startRow);
//        }
//        ByteArrayOutputStream output = new ByteArrayOutputStream();
//        workbook.write(output);
//        workbook.close();
//        return output;
//    }

    private static int groupRowByString(Workbook workbook, String fromString, String toString, Integer startRow) {
        Sheet sheet = workbook.getSheetAt(0);
        int fromRow;

        //Assume that value you need to check in column 1
        for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getCell(1) != null) {
                if (row.getCell(1).getStringCellValue().equals(fromString)) {
                    fromRow = row.getRowNum();

                    for (int j = fromRow + 1; j <= sheet.getLastRowNum(); j++) {
                        Row toRowCandidate = sheet.getRow(j);
                        if (toRowCandidate != null && toRowCandidate.getCell(1) != null) {
                            if (toRowCandidate.getCell(1).getStringCellValue().equals(toString)) {
                                groupRow(workbook, fromRow, j);
                                return j + 1;
                            }
                        }
                    }
                }
            }
        }
        return startRow;
    }

    private static void groupRow(Workbook workbook, Integer fromRow, Integer toRow) {
        Sheet sheet = workbook.getSheetAt(0);
        sheet.groupRow(fromRow, toRow - 1);
    }

}
