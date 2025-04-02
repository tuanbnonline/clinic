package vn.vietlife.adminservice.exception.payload

data class ErrorPayload(val code: String, val message: String, val data: Any? = null)
