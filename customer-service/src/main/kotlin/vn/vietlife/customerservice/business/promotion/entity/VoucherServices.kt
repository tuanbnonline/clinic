package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*

@Entity
@Table(name = "voucher_services")
class VoucherServices(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var voucherCode: String? = null,
    var serviceId: Long? = null,
) {
}