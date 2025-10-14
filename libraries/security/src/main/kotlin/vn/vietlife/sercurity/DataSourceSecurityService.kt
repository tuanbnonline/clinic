package vn.vietlife.sercurity

import vn.vietlife.sercurity.dto.VerifyActionParam

interface DataSourceSecurityService {
    fun verify(param: VerifyActionParam)
}
