package vn.vietlife.exception

class NoDataToExportException(
    message: String = "Không có dữ liệu"
): RuntimeException(message)
