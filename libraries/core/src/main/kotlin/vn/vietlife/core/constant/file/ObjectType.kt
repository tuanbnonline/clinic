package vn.vietlife.core.constant.file

enum class ObjectType(
    val tableName: String,
) {
    EMPLOYEE("employee"),
    SERVICE_PRICE("service_price"),
    SERVICE_RESULT_PROCEDURE("service_result_procedure"),
    SERVICE_RESULT_HEADER("service_result_header"),
    MICROBIOLOGY("microbiology_service_test_result"),
    PATHOLOGY("pathology_service_test_result"),

    SURGERY_REPORT("surgery_report"),
}