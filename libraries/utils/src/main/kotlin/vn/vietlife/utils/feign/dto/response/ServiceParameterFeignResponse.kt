package vn.vietlife.utils.feign.dto.response

import vn.vietlife.core.constant.lis.LisTypeData
import java.util.*

 class ServiceParameterFeignResponse{
     var id: UUID? = null

     var serviceId: UUID? = null

     var parameterCode: String? = null

     var parameterName: String? = null

     var typeData: LisTypeData? = null

     var isActive: Boolean = false

     var orderNum: Int? = null
}
interface ServiceParameterTypeDataFeignResponse {
    val parameterId: UUID?
    val typeData: LisTypeData?
}