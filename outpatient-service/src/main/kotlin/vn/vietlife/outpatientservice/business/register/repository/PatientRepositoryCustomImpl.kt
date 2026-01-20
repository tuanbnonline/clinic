package vn.vietlife.outpatientservice.business.register.repository

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import jakarta.persistence.Tuple
import org.springframework.data.domain.*
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponseDTO

@Repository
class PatientRepositoryCustomImpl(
    @PersistenceContext
    private val entityManager: EntityManager
) : PatientRepositoryCustom {

    val sqlData = StringBuilder()
    val sqlCount = StringBuilder()

    override fun searchCustomerCustom(
        searchModel: PatientSearchRequestDTO,
        pageable: Pageable
    ): Page<CustomerResponseDTO> {

        sqlData.clear()
        sqlCount.clear()

        val params = mutableMapOf<String, Any>()

        val dup = searchModel.duplicateCustomerItems

        //check DUPLICATE
        if (!dup.isNullOrEmpty()) {
            when {
                dup.containsAll(listOf("full_name", "date_of_birth", "gender")) -> {
                    sqlData.append("""
                        WITH duplicate AS (
                            SELECT full_name, date_of_birth, gender
                            FROM hms.patient
                            WHERE is_active = true AND is_deleted = false
                            GROUP BY full_name, date_of_birth, gender
                            HAVING COUNT(*) > 1
                        )
                    """)
                    sqlCount.append("""
                        WITH duplicate AS (
                            SELECT full_name, date_of_birth, gender
                            FROM hms.patient
                            WHERE is_active = true AND is_deleted = false
                            GROUP BY full_name, date_of_birth, gender
                            HAVING COUNT(*) > 1
                        )
                    """)
                }

                dup.containsAll(listOf("full_name", "date_of_birth", "gender", "phone_number")) -> {
                    sqlData.append("""
                        WITH duplicate AS (
                            SELECT full_name, date_of_birth, gender, phone_number
                            FROM hms.patient
                            WHERE is_active = true AND is_deleted = false
                            GROUP BY full_name, date_of_birth, gender, phone_number
                            HAVING COUNT(*) > 1
                        )
                    """)
                    sqlCount.append("""
                        WITH duplicate AS (
                            SELECT full_name, date_of_birth, gender, phone_number
                            FROM hms.patient
                            WHERE is_active = true AND is_deleted = false
                            GROUP BY full_name, date_of_birth, gender, phone_number
                            HAVING COUNT(*) > 1
                        )
                    """)
                }
            }
        }

        sqlCount.append("""SELECT COUNT(*) FROM hms.patient p """)

        sqlData.append("""
           select site.name          as site,
               p.id                  as id,
               p.code                as code,
               p.full_name           as fullName,
               p.date_of_birth       as dateOfBirth,
               gender.name           as genderName,
               gender.id             as genderId,
               gender.id             as gender,
               p.phone_number        as phoneNumber,
               p.address             as address,
               p.address_id          as addressId,
               p.full_address        as fullAddress,
               p.email               as email,
               p.national_id         as nationalId,
               p.passport_number     as passportNumber,
               p.id_num              as idNum,
               p.id_issue_date       as idIssueDate,
               p.id_issue_by         as idIssueBy,
               p.id_expired_date     as idExpiredDate,
               p.ethnic_id           as ethnicId,
               p.religion_id         as religionId,
               p.career_id           as careerId,
               p.work_place_address  as workPlaceAddress,
               p.created_at          as createdAt,
               register.register_date as registerDate
            FROM hms.patient p
        """)

        // JOIN DUP
        if (!dup.isNullOrEmpty()) {
            when {
                dup.containsAll(listOf("full_name", "date_of_birth", "gender")) -> {
                    sqlData.append("""
                        JOIN duplicate
                          ON duplicate.full_name = p.full_name
                         AND duplicate.date_of_birth = p.date_of_birth
                         AND duplicate.gender = p.gender
                    """)
                    sqlCount.append("""
                        JOIN duplicate
                          ON duplicate.full_name = p.full_name
                         AND duplicate.date_of_birth = p.date_of_birth
                         AND duplicate.gender = p.gender
                    """)
                }

                dup.containsAll(listOf("full_name", "date_of_birth", "gender", "phone_number")) -> {
                    sqlData.append("""
                        JOIN duplicate
                          ON duplicate.full_name = p.full_name
                         AND duplicate.date_of_birth = p.date_of_birth
                         AND duplicate.gender = p.gender
                         AND duplicate.phone_number = p.phone_number
                    """)
                    sqlCount.append("""
                        JOIN duplicate
                          ON duplicate.full_name = p.full_name
                         AND duplicate.date_of_birth = p.date_of_birth
                         AND duplicate.gender = p.gender
                         AND duplicate.phone_number = p.phone_number
                    """)
                }
            }
        }

        appendJoin("""
            LEFT JOIN system.sys_site site
                   ON p.site_id = site.id
                  AND site.is_deleted = false
                  AND site.is_active = true

            LEFT JOIN system.sys_category gender
                   ON p.gender = gender.id
                  AND gender.is_deleted = false
                  AND gender.is_active = true

            LEFT JOIN LATERAL (
                SELECT r.register_date
                FROM hms.register r
                WHERE r.patient_id = p.id
                  AND r.is_deleted = false
                  AND r.is_active = true
                ORDER BY r.register_date DESC
                LIMIT 1
            ) register ON true

            WHERE p.is_active = true
              AND p.is_deleted = false
        """)

        if (!searchModel.pid.isNullOrBlank()) {
            appendWhere(" AND lower(p.code) LIKE :pid")
            params["pid"] = "%${searchModel.pid!!.lowercase()}%"
        }

        if (!searchModel.fullName.isNullOrBlank()) {
            appendWhere(" AND lower(unaccent(p.full_name)) LIKE :fullName")
            params["fullName"] = "%${searchModel.fullName!!.lowercase()}%"
        }

        if (!searchModel.phoneNumber.isNullOrBlank()) {
            appendWhere(" AND lower(p.phone_number) LIKE :phoneNumber")
            params["phoneNumber"] = "%${searchModel.phoneNumber!!.lowercase()}%"
        }

        if (searchModel.gender != null) {
            appendWhere(" AND p.gender = :gender")
            params["gender"] = searchModel.gender!!
        }

        if (!searchModel.fullAddress.isNullOrBlank()) {
            appendWhere(" AND lower(p.full_address) LIKE :fullAddress")
            params["fullAddress"] = "%${searchModel.fullAddress!!.lowercase()}%"
        }

        if (searchModel.site != null) {
            appendWhere(" AND p.site_id = :site")
            params["site"] = searchModel.site!!
        }

        if (searchModel.createdFrom != null) {
            appendWhere(" AND p.created_at >= :createdFrom")
            params["createdFrom"] = searchModel.createdFrom!!
        }

        if (searchModel.createdTo != null) {
            appendWhere(" AND p.created_at <= :createdTo")
            params["createdTo"] = searchModel.createdTo!!
        }

        if (searchModel.dateOfBirthFrom != null) {
            appendWhere(" AND p.date_of_birth >= :dobFrom")
            params["dobFrom"] = searchModel.dateOfBirthFrom!!
        }

        if (searchModel.dateOfBirthTo != null) {
            appendWhere(" AND p.date_of_birth <= :dobTo")
            params["dobTo"] = searchModel.dateOfBirthTo!!
        }

        @Suppress("SqlNoDataSourceInspection")
        val queryData = "$sqlData ORDER BY p.created_at DESC NULLS LAST"

        //query data
        val query = entityManager.createNativeQuery(queryData, Tuple::class.java)
        params.forEach { (k, v) -> query.setParameter(k, v) }

        query.firstResult = pageable.offset.toInt()
        query.maxResults = pageable.pageSize

        val tuples: List<Tuple> = query.resultList.map { it as Tuple }

        val content = tuples.map { CustomerResponseDTO.from(it) }

        //query count
        @Suppress("SqlNoDataSourceInspection")
        val countQuery = entityManager.createNativeQuery(sqlCount.toString())
        params.forEach { (k, v) -> countQuery.setParameter(k, v) }

        val total = (countQuery.singleResult as Number).toLong()

        return PageImpl(content, pageable, total)
    }

    fun appendWhere(condition: String) {
        sqlData.append(condition)
        sqlCount.append(condition)
    }

    fun appendJoin(condition: String) {
        sqlData.append(condition)
        sqlCount.append(condition)
    }

}
