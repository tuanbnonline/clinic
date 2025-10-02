package vn.vietlife.reportservice.form.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.util.*

@Entity(name = "hms_print_report")
class PrintReportEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID,
) {
}