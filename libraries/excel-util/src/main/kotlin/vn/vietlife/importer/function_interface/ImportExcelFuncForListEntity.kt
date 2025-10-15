package vn.vietlife.importer.function_interface;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.SAXException;
import vn.vietlife.importer.jxls.reader.ReadImportResponse;

import java.io.IOException;
import java.util.List;

@FunctionalInterface
public interface ImportExcelFuncForListEntity<T> {
    ReadImportResponse<List<T>> importExcelFunc(MultipartFile excel) throws IOException, InvalidFormatException, SAXException;
}
