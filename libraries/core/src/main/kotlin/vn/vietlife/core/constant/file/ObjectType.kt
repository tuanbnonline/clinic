package vn.vietlife.core.constant.file

enum class ObjectType(
    val tableName: String,
) {
    EMPLOYEE("employee"),
    SERVICE_PRICE("service_price"),
    SERVICE_RESULT_PROCEDURE("service_result_procedure"),
    SURGERY_REPORT("surgery_report"),
}