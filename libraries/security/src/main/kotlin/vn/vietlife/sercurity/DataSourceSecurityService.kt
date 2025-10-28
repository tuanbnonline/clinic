package vn.vietlife.sercurity

interface DataSourceSecurityService {
    fun verifyByMergeUserMenuAction(param: VerifyActionParam): Boolean
}
