package vn.vietlife.importer.jxls.reader

import org.jxls.reader.XLSReadStatus

data class ReadImportResponse<T>(
    var model: T? = null,
    var readStatus: XLSReadStatus,
    var scalarValues: Map<String, Any?>? = null,
)
