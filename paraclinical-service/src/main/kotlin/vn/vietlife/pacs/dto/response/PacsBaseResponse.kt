package vn.vietlife.pacs.dto.response

class PacsBaseResponse<T> (
    var status: String,
    var data: T?,
    var code: String,
)
