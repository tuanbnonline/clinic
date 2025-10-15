package vn.vietlife.importer.function_interface;

import org.springframework.lang.Nullable;
import vn.vietlife.importer.jxls.reader.ReadImportResponse;

public interface SetScalarValueForEntity<T> {

    void setScalarValueForEntity(ReadImportResponse<T> result, @Nullable Enum enumType);
}
