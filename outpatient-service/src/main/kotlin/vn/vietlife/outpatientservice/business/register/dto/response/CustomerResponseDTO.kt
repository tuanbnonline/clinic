package vn.vietlife.outpatientservice.business.register.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.persistence.Tuple
import java.sql.Date
import java.sql.Timestamp
import java.time.LocalDate
import java.util.UUID

@JsonInclude(JsonInclude.Include.NON_NULL)
data class CustomerResponseDTO(
    val site: String? = null,
    val id: UUID? = null,
    val fullName: String? = null,
    val code: String? = null,
    val dateOfBirth: LocalDate? = null,
    val gender: UUID? = null,
    val genderId: UUID? = null,
    val genderName: String? = null,
    val phoneNumber: String? = null,
    val address: String? = null,
    val fullAddress: String? = null,
    val addressId: UUID? = null,
    val email: String? = null,
    val nationalId: UUID? = null,
    val passportNumber: String? = null,
    val idNum: String? = null,
    val idIssueDate: LocalDate? = null,
    val idIssueBy: String? = null,
    val idExpiredDate: LocalDate? = null,
    val ethnicId: UUID? = null,
    val religionId: UUID? = null,
    val careerId: UUID? = null,
    val workPlaceAddress: String? = null,
    val createdAt: LocalDate? = null,
    val registerDate: LocalDate? = null,
) {
    companion object {

        private fun Any?.toLocalDate(): LocalDate? =
            when (this) {
                is Date -> this.toLocalDate()
                is Timestamp -> this.toLocalDateTime().toLocalDate()
                else -> null
            }

        fun from(t: Tuple): CustomerResponseDTO =
            CustomerResponseDTO(
                site = t["site"] as String?,
                id = t["id"] as UUID?,

                fullName = t["fullName"] as String?,
                code = t["code"] as String?,
                dateOfBirth = t["dateOfBirth"].toLocalDate(),

                gender = t["gender"] as UUID?,
                genderId = t["genderId"] as UUID?,
                genderName = t["genderName"] as String?,

                phoneNumber = t["phoneNumber"] as String?,
                address = t["address"] as String?,
                fullAddress = t["fullAddress"] as String?,
                addressId = t["addressId"] as UUID?,

                email = t["email"] as String?,
                nationalId = t["nationalId"] as UUID?,

                passportNumber = t["passportNumber"] as String?,
                idNum = t["idNum"] as String?,

                idIssueDate = t["idIssueDate"].toLocalDate(),
                idIssueBy = t["idIssueBy"] as String?,
                idExpiredDate = t["idExpiredDate"].toLocalDate(),

                ethnicId = t["ethnicId"] as UUID?,
                religionId = t["religionId"] as UUID?,
                careerId = t["careerId"] as UUID?,

                workPlaceAddress = t["workPlaceAddress"] as String?,
                createdAt = t["createdAt"].toLocalDate(),
                registerDate = t["registerDate"].toLocalDate(),
            )
    }
}
