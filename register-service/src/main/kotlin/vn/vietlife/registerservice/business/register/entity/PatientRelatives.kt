package vn.vietlife.registerservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate

@Entity
@Table(name = "his_patient_relatives")
class PatientRelatives(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var site: String,
    var patientId: Long,
    var relation: Long,
    var fullName: String,
    var dateOfBirth: LocalDate,
    var yearOfBirth: Long,
    var gender: Long? = null,
    var age: Long? = null,
    var phoneNumber: String? = null,
    var fullAddress: String? = null,
    var workPlace: String? = null,
    var workPlaceAddress: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
) : BaseEntity() {
}