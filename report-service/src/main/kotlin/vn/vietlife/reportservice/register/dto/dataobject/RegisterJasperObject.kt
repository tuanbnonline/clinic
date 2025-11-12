package vn.vietlife.reportservice.register.dto.dataobject

import vn.vietlife.reportservice.register.dto.projection.RegisterProjection
import vn.vietlife.reportservice.register.dto.projection.RegisterServiceProjection

data class RegisterJasperObject(
    val general: RegisterProjection? = null,
    val details: List<RegisterServiceProjection> = emptyList(),
)
