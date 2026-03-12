package vn.vietlife.outpatientservice.business.register.repository

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import jakarta.persistence.Tuple
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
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
            val fields = dup.joinToString(", ")

            sqlData.append(
                """
                WITH duplicate AS (
                    SELECT $fields
                    FROM hms.patient
                    WHERE is_active = true AND is_deleted = false
                    GROUP BY $fields
                    HAVING COUNT(*) > 1
                )
            """
            )

            sqlCount.append(
                """
                WITH duplicate AS (
                    SELECT $fields
                    FROM hms.patient
                    WHERE is_active = true AND is_deleted = false
                    GROUP BY $fields
                    HAVING COUNT(*) > 1
                )
            """
            )
        }

        sqlCount.append("""SELECT COUNT(*) FROM hms.patient p """)

        sqlData.append(
            """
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
        """
        )

        // JOIN DUP
        if (!dup.isNullOrEmpty()) {
            val joinCondition = dup.joinToString("\n AND ") { field ->
                "duplicate.$field = p.$field"
            }

            sqlData.append(
                """
                JOIN duplicate
                  ON $joinCondition
            """
            )

            sqlCount.append(
                """
                JOIN duplicate
                  ON $joinCondition
            """
            )
        }

        appendJoin(
            """
            LEFT JOIN system.sys_site site
                   ON p.site_id = site.id
                  AND site.is_deleted = false
                  AND site.is_active = true

            LEFT JOIN system.sys_category gender
                   ON p.gender = gender.id
                  AND gender.is_deleted = false
                  AND gender.is_active = true

            LEFT JOIN (
                SELECT DISTINCT ON (r.patient_id)
                       r.patient_id,
                       r.register_date
                FROM hms.register r
                WHERE r.is_deleted = false
                  AND r.is_active = true
                ORDER BY r.patient_id, r.register_date DESC NULLS LAST
            ) register ON register.patient_id = p.id

            WHERE p.is_active = true
              AND p.is_deleted = false
        """
        )

        if (!searchModel.pid.isNullOrBlank()) {
            appendWhere(" AND lower(p.code) LIKE :pid")
            params["pid"] = "%${searchModel.pid!!.lowercase()}%"
        }

        if (!searchModel.fullName.isNullOrBlank()) {
            appendWhere(" AND lower(unaccent(p.full_name)) LIKE unaccent(:fullName)")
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
        val orderBy = buildOrderBy(pageable)
        val queryData = "$sqlData $orderBy"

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

    fun buildOrderBy(pageable: Pageable, alias: String? = null, defaultOrder: String? = null): String {
        if (pageable.sort.isUnsorted) {
            return defaultOrder?.let { "ORDER BY $it" } ?: ""
        }

        val orderClause = pageable.sort.joinToString(", ") { order ->
            val column = alias?.let { "$it.${order.property}" } ?: order.property
            "$column ${order.direction.name}"
        }

        return "ORDER BY $orderClause"
    }

}
