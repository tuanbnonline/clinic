package vn.vietlife.reportservice.form.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "print_report")
class PrintReportEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID,
) {
}