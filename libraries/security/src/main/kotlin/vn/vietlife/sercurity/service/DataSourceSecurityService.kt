package vn.vietlife.sercurity.service

import vn.vietlife.sercurity.VerifyActionParam

interface DataSourceSecurityService {
    fun verifyByMergeUserMenuAction(param: VerifyActionParam): Boolean
}
