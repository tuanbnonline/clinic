package vn.vietlife.sercurity

import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.VerifyActionParam

@Component
class CacheSecurityService() : DataSourceSecurityService {

    override fun verify(param: VerifyActionParam) {
        TODO("Not yet implemented")
    }

}
