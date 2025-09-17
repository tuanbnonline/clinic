package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import java.util.*



@Entity
@Table(name = "sys_map_type_fee_cancel_return")
class MapTypePaymentCancelReturn(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var feeType: FeeType? = null,
    var typeCancel: String? = null,
    var typeReturn: String? = null,
) {
}

enum class FeeType {
    T,     // Thu phí chỉ định
    A,     // Tạm ứng
    H,     // Hoàn trả
    G,     // Thu gói
    P      // Thu thuốc
}