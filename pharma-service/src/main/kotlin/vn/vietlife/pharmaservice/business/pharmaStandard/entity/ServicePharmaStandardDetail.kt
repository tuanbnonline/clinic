package vn.vietlife.pharmaservice.business.pharmaStandard.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "service_pharma_standard_dt")
class ServicePharmaStandardDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var servicePharmaStandardId: UUID? = null,
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var quantity: Double? = null,
    var note: String? = null,
)