package vn.vietlife.reportservice.form.payload


data class RegisterOrderPrintRequest(
    var registerOrderNumbers: MutableList<String> = mutableListOf(),
)
