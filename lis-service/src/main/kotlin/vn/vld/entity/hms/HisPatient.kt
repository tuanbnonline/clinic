package vn.vld.entity.hms

import jakarta.persistence.*
import org.springframework.data.annotation.Immutable

@Entity
@Immutable
@Table(name = "his_patient", schema = "hms")
class HisPatient(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
)
