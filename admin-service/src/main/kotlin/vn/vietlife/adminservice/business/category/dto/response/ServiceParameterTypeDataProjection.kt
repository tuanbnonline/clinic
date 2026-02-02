package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.core.constant.lis.LisTypeData
import java.util.UUID

interface ServiceParameterTypeDataProjection {
    val parameterId: UUID?
    val typeData: LisTypeData?
}