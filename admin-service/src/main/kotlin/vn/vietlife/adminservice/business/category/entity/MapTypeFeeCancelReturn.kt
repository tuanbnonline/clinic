package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.MapTypeFeeCancelReturnEnumType
import vn.vietlife.core.constant.admin.MapTypeFeeCancelReturn
import vn.vietlife.utils.abac.ResourceDef
import java.util.*


@ResourceDef(code = "MAP_TYPE_FEE_CANCEL_RETURN", name = "Ánh xạ loại hủy/hoàn phí")
@Entity
@Table(schema = "system", name = "sys_map_type_fee_cancel_return")
class MapTypePaymentCancelReturn(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Type(MapTypeFeeCancelReturnEnumType::class)
    @Column(columnDefinition = "system.map_type_fee_cancel_return")
    var feeType: MapTypeFeeCancelReturn? = null,
    var typeCancel: String? = null,
    var typeReturn: String? = null,
)

//enum class FeeType {
//    T,     // Thu phí chỉ định
//    A,     // Tạm ứng
//    H,     // Hoàn trả
//    G,     // Thu gói
//    P      // Thu thuốc
//}