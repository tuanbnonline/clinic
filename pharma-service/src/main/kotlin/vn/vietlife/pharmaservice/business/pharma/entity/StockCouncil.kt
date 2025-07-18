package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*

@Entity
@Table(name = "stock_council")
class StockCouncil(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var psdId: Long? = null,
    var employeeId: Long? = null,
    var employee: String? = null,
) {
}