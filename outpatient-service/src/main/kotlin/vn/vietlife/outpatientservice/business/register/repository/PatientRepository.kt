package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerProjection
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponse
import vn.vietlife.outpatientservice.business.register.dto.response.PatientCategoryResponse
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import java.util.*

interface PatientRepository : JpaRepository<PatientEntity, UUID> {


    @Query(
        """
        SELECT p 
        FROM PatientEntity p
        WHERE (COALESCE(:#{#search.pid}, NULL) IS NULL OR CAST(FUNCTION('unaccent', p.code) AS STRING) ILIKE CONCAT('%', FUNCTION('unaccent', :#{#search.pid}, '%')))
        AND (COALESCE(:#{#search.fullName}, NULL) IS NULL OR CAST(FUNCTION('unaccent', p.fullName) AS STRING) ILIKE CONCAT('%', FUNCTION('unaccent', :#{#search.fullName}, '%')))
        AND (COALESCE(:#{#search.dateOfBirth}, NULL) IS NULL OR p.dateOfBirth = :#{#search.dateOfBirth})
        AND (COALESCE(:#{#search.phoneNumber}, NULL) IS NULL OR CAST(FUNCTION('unaccent', p.phoneNumber) AS STRING) ILIKE CONCAT('%', FUNCTION('unaccent', :#{#search.phoneNumber}, '%')))
        AND (COALESCE(:#{#search.gender}, NULL) IS NULL OR p.gender = :#{#search.gender})
        AND (COALESCE(:#{#search.idNum}, NULL) IS NULL OR p.idNum = :#{#search.idNum})
        AND p.isActive = true AND p.isDeleted = false
    """
    )
    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<PatientEntity>

    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.register.dto.response.PatientCategoryResponse(p) 
        FROM PatientEntity p
        WHERE (CAST(FUNCTION('unaccent', p.code) AS STRING) ILIKE CAST(FUNCTION('unaccent', :keyword) AS STRING) 
            OR CAST(FUNCTION('unaccent', p.fullName) AS STRING) ILIKE CAST(FUNCTION('unaccent', :keyword) AS STRING))
            AND p.isActive = true AND p.isDeleted = false
    """
    )
    fun search(keyword: String, pageable: Pageable): Page<PatientCategoryResponse>


    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponse(p,null)
        FROM PatientEntity p
        WHERE p.id = :id
        AND p.isActive = true AND p.isDeleted = false
    """
    )
    fun findCustomerByIdDetail(id: UUID): CustomerResponse?


    @Query(
        """
        SELECT site.name             as site,
                p.id                as id,
               p.code                as code,
               p.full_name           as fullName,
               p.date_of_birth       as dateOfBirth,
               gender.name              as gender,
               p.phone_number        as phoneNumber,
               p.address             as address,
               p.address_id          as addressId,
               p.full_address          as fullAddress,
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
               p.created_at  as created_at
        FROM hms.patient p
                 LEFT JOIN system.sys_category site ON p.site = site.id AND site.is_deleted = false AND site.is_active = true
                 LEFT JOIN system.sys_category gender
                           ON p.gender = gender.id AND gender.is_deleted = false AND gender.is_active = true
        WHERE (COALESCE(:#{#searchModel.pid}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.pid}, '%')))
        AND (COALESCE(:#{#searchModel.fullName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.fullName}, '%')))
        AND (COALESCE(:#{#searchModel.dateOfBirth}, NULL) IS NULL OR p.date_of_birth = :#{#searchModel.dateOfBirth})
        AND (COALESCE(:#{#searchModel.phoneNumber}, NULL) IS NULL OR LOWER(UNACCENT(p.phone_number)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.phoneNumber}, '%')))
        AND (COALESCE(:#{#searchModel.gender}, NULL) IS NULL OR p.gender = :#{#searchModel.gender})
        AND (COALESCE(:#{#searchModel.fullAddress}, NULL) IS NULL OR LOWER(UNACCENT(p.full_address)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.fullAddress}, '%')))
        AND (COALESCE(:#{#searchModel.site}, NULL) IS NULL OR p.site = :#{#searchModel.site})
        AND (COALESCE(:#{#searchModel.createdFrom}, NULL) IS NULL OR p.created_at >= :#{#searchModel.createdFrom})
        AND (COALESCE(:#{#searchModel.createdTo}, NULL) IS NULL OR p.created_at <= :#{#searchModel.createdTo})
        AND p.is_active = true AND p.is_deleted = false
    """, nativeQuery = true
    )
    fun searchCustomer(searchModel: PatientSearchRequestDTO, pageable: Pageable): Page<CustomerProjection>

    @Query(
        """
        SELECT p.*,
            gender.name AS genderName,
            national.name AS nationalName,
            ethnic.name AS ethnicName,
            religion.name AS religionName,
            career.name AS careerName,
            idDocType.name AS idDocTypeName,
            idDocType.code AS idDocTypeCode
        FROM hms.patient p
            LEFT JOIN system.sys_category gender ON p.gender = gender.id AND gender.is_deleted = false AND gender.is_active = true
            LEFT JOIN system.sys_category national ON p.national_id = national.id AND national.is_deleted = false AND national.is_active = true
            LEFT JOIN system.sys_category ethnic ON p.ethnic_id = ethnic.id AND ethnic.is_deleted = false AND ethnic.is_active = true
            LEFT JOIN system.sys_category religion ON p.religion_id = religion.id AND religion.is_deleted = false AND religion.is_active = true
            LEFT JOIN system.sys_category career ON p.career_id = career.id AND career.is_deleted = false AND career.is_active = true
            LEFT JOIN system.sys_category idDocType ON p.id_doc_type = idDocType.id AND idDocType.is_deleted = false AND idDocType.is_active = true
        WHERE p.id = :id
    """, nativeQuery = true
    )
    fun findByIdGeneral(id: UUID): CustomerProjection


}