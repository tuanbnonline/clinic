package vn.vietlife.adminservice.business.category.dto.response

interface UserInfo {
    fun getAccount(): String
    fun getHisID(): String
    fun getName(): String
    fun getJobTitle(): String
}