package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.MoreInfo
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.Primary

data class RegisterDetailResponse(
    val id: Long? = null,
    var primary: Primary? = null,
    var moreInfo: MoreInfo? = null,
)
