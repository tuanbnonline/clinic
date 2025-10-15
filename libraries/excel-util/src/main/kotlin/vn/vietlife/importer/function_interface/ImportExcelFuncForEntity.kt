package vn.vietlife.importer.function_interface

import org.apache.poi.openxml4j.exceptions.InvalidFormatException
import org.springframework.web.multipart.MultipartFile
import org.xml.sax.SAXException
import vn.vietlife.importer.jxls.reader.ReadImportResponse
import java.io.IOException

fun interface ImportExcelFuncForEntity<T> {
    @Throws(IOException::class, InvalidFormatException::class, SAXException::class)
    fun importExcelFunc(excel: MultipartFile): ReadImportResponse<T>
}