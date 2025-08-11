package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "his_patient_relatives")
class PatientRelativesEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var patientId: UUID,
    var relation: UUID? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Long? = null,
    var gender: UUID? = null,
    var age: Long? = null,
    var phoneNumber: String? = null,
    var fullAddress: String? = null,
    var workPlace: String? = null,
    var workPlaceAddress: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
) : BaseEntity() {

}