package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "stock_council")
class StockCouncil(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var psdId: UUID? = null,
    var employeeId: UUID? = null,
    var employee: String? = null,
)