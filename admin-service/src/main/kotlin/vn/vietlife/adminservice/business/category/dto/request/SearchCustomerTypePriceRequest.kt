package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchCustomerTypePriceRequest(
    //đối tượng khách hàng: là đối tượng KCB trong danh mục dùng chung: register_type
    var customerType: UUID? = null,
    var objectType: ObjectType,
) {
    enum class ObjectType {
        SERVICE,
        PHARMA
    }
}
