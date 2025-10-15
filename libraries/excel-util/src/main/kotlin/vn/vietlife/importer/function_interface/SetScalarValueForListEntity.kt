package vn.vietlife.importer.function_interface;

import org.springframework.lang.Nullable;
import vn.vietlife.importer.jxls.reader.ReadImportResponse;

import java.util.List;

public interface SetScalarValueForListEntity<T> {

    default void setScalarValueForListEntity(ReadImportResponse<List<T>> result, @Nullable Enum enumType) {
    }

    default void applyValueForListEntity(List<T> result, @Nullable Enum enumType) {
    }
}
