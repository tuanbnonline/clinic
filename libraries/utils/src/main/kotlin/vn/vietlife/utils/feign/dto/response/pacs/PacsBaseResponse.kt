package vn.vietlife.utils.feign.dto.response.pacs

class PacsBaseResponse<T> (
    var status: String,
    var data: T?,
    var code: String,
)