package vn.vietlife.core.constant.file

enum class ObjectType(
    val tableName: String,
) {
    EMPLOYEE("employee"),
    SERVICE_PRICE("service_price"),
    SERVICE_RESULT_PROCEDURE("service_result_procedure"),
    SERVICE_RESULT_HEADER("service_result_header"),
    MICRO_OBSERVATION("micro_observation_service_test_result"),
    PATHOLOGY("pathology_service_test_result"),

    SURGERY_REPORT("surgery_report"),
    SERVICE_RESULT_FUNCTION_TEST("service_result_function_test"),
    SERVICE_RESULT_RADIOLOGY("service_result_radiology"),
    PARACLI_RESULT_TEMPLATE("paracli_result_template"),
    MICRO_OBSERVATION_SERVICE_TEST_RESULT("micro_observation_service_test_result"),
    PATIENT("patient"),
    REGISTER_OUTSIDE_DOCUMENT("register_outside_document"),
    INVENTORY_CHECK("inventory_check"),
    STOCK_DRUG_DISPOSAL("stock_drug_disposal"),
    STOCK_CLEARANCE("stock_clearance"),

    REGISTER_SERVICE("register_service"),
}