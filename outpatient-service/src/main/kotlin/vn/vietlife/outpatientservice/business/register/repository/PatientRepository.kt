package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.request.IsSamePatientRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerProjection
import vn.vietlife.outpatientservice.business.register.dto.response.PatientCategoryResponse
import vn.vietlife.outpatientservice.business.register.dto.response.projection.PatientEntityProjection
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import java.util.*

interface PatientRepository : JpaRepository<PatientEntity, UUID>, PatientRepositoryCustom {


    @Query(
        """
        select p.*,
                gender.name as genderName
        from hms.patient p
            left join system.sys_category gender on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
        where (coalesce(:#{#search.pid},null) is null or unaccent(p.code) ilike concat('%',lower(unaccent(:#{#search.pid})),'%'))
        and (coalesce(:#{#search.fullName},null) is null or unaccent(p.full_name) ilike concat('%',lower(unaccent(:#{#search.fullName})),'%'))
        and (coalesce(:#{#search.dateOfBirth},null) is null or p.date_of_birth = :#{#search.dateOfBirth} )
        and (coalesce(:#{#search.phoneNumber},null) is null or p.phone_number ilike concat('%',lower(:#{#search.phoneNumber}),'%'))
        and (coalesce(:#{#search.gender},null) is null or p.gender = :#{#search.gender})
        and (coalesce(:#{#search.idNum},null) is null or p.id_num = :#{#search.idNum})
        and p.is_active = true and p.is_deleted = false
    """,
        nativeQuery = true
    )
    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<PatientEntityProjection>

    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.register.dto.response.PatientCategoryResponse(p) 
        FROM PatientEntity p
        WHERE (p.code ILIKE :keyword OR p.fullName ILIKE :keyword)
            AND p.isActive = true AND p.isDeleted = false
    """
    )
    fun search(keyword: String, pageable: Pageable): Page<PatientCategoryResponse>


    @Query(
        """
        select p
        from PatientEntity p
        where p.id = :id
        and p.isActive = true and p.isDeleted = false
    """
    )
    fun findCustomerByIdDetail(id: UUID): PatientEntity?


    @Query(
        """
        select site.name             as site,
                p.id                as id,
               p.code                as code,
               p.full_name           as fullName,
               p.date_of_birth       as dateOfBirth,
               gender.name              as genderName,
               gender.id as genderId,
               gender.id as gender,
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
               p.created_at  as createdAt,
               register.register_date as registerDate
        from hms.patient p
                 left join system.sys_site site on p.site_id = site.id and site.is_deleted = false and site.is_active = true
                 left join system.sys_category gender
                           on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
                 LEFT JOIN LATERAL (
                    select r.register_date
                    from hms.register r
                    where r.patient_id = p.id
                      and r.is_deleted = false
                      and r.is_active = true
                    order by r.register_date desc
                    limit 1
                 ) register on true
        where (coalesce(:#{#searchModel.pid},null) is null or lower(p.code) like concat('%',lower(:#{#searchModel.pid}),'%'))
        and (coalesce(:#{#searchModel.fullName},null) is null or lower(unaccent(p.full_name)) like concat('%',lower(unaccent(:#{#searchModel.fullName})),'%'))
        and (coalesce(:#{#searchModel.dateOfBirth},null) is null or p.date_of_birth = :#{#searchModel.dateOfBirth} )
        and (coalesce(:#{#searchModel.phoneNumber},null) is null or lower(p.phone_number) like concat('%',lower(:#{#searchModel.phoneNumber}),'%'))
        and (coalesce(:#{#searchModel.gender},null) is null or p.gender = :#{#searchModel.gender})
        and (coalesce(:#{#searchModel.fullAddress},null) is null or lower(p.full_address) like concat('%',lower(:#{#searchModel.fullAddress}),'%'))
        and (coalesce(:#{#searchModel.site},null) is null or p.site_id = :#{#searchModel.site})
        and (coalesce(:#{#searchModel.createdFrom},null) is null or p.created_at >= :#{#searchModel.createdFrom})
        and (coalesce(:#{#searchModel.createdTo},null) is null or p.created_at <= :#{#searchModel.createdTo})
        and (coalesce(:#{#searchModel.dateOfBirthFrom},null) is null or p.date_of_birth >= :#{#searchModel.dateOfBirthFrom})
        and (coalesce(:#{#searchModel.dateOfBirthTo},null) is null or p.date_of_birth <= :#{#searchModel.dateOfBirthTo})
        and p.is_active = true and p.is_deleted = false
    """,
    countQuery = """
        select count(p.id)
        from hms.patient p
                 left join system.sys_site site on p.site_id = site.id and site.is_deleted = false and site.is_active = true
                 left join system.sys_category gender
                           on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
                 LEFT JOIN LATERAL (
                    select r.register_date
                    from hms.register r
                    where r.patient_id = p.id
                      and r.is_deleted = false
                      and r.is_active = true
                    order by r.register_date desc
                    limit 1
                 ) register on true
        where (coalesce(:#{#searchModel.pid},null) is null or lower(p.code) like concat('%',lower(:#{#searchModel.pid}),'%'))
        and (coalesce(:#{#searchModel.fullName},null) is null or lower(unaccent(p.full_name)) like concat('%',lower(unaccent(:#{#searchModel.fullName})),'%'))
        and (coalesce(:#{#searchModel.dateOfBirth},null) is null or p.date_of_birth = :#{#searchModel.dateOfBirth} )
        and (coalesce(:#{#searchModel.phoneNumber},null) is null or lower(p.phone_number) like concat('%',lower(:#{#searchModel.phoneNumber}),'%'))
        and (coalesce(:#{#searchModel.gender},null) is null or p.gender = :#{#searchModel.gender})
        and (coalesce(:#{#searchModel.fullAddress},null) is null or lower(p.full_address) like concat('%',lower(:#{#searchModel.fullAddress}),'%'))
        and (coalesce(:#{#searchModel.site},null) is null or p.site_id = :#{#searchModel.site})
        and (coalesce(:#{#searchModel.createdFrom},null) is null or p.created_at >= :#{#searchModel.createdFrom})
        and (coalesce(:#{#searchModel.createdTo},null) is null or p.created_at <= :#{#searchModel.createdTo})
        and (coalesce(:#{#searchModel.dateOfBirthFrom},null) is null or p.date_of_birth >= :#{#searchModel.dateOfBirthFrom})
        and (coalesce(:#{#searchModel.dateOfBirthTo},null) is null or p.date_of_birth <= :#{#searchModel.dateOfBirthTo})
        and p.is_active = true and p.is_deleted = false
    """,
        nativeQuery = true
    )
    fun searchCustomer(searchModel: PatientSearchRequestDTO, pageable: Pageable): Page<CustomerProjection>

    @Query(
        """
        select p.*,
            gender.name as genderName,
            gender.id as genderId,
            national.name as nationalName,
            ethnic.name as ethnicName,
            religion.name as religionName,
            career.name as careerName,
            idDocType.name as idDocTypeName,
            idDocType.code as idDocTypeCode,
            membership_card.name as membershipCardName,
            city.name as cityName,
            ward.name as wardName,
            att.storage_path as avatarPath
        from hms.patient p
            left join system.sys_category gender on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
            left join system.sys_category national on p.national_id = national.id and national.is_deleted = false and national.is_active = true
            left join system.sys_category ethnic on p.ethnic_id = ethnic.id and ethnic.is_deleted = false and ethnic.is_active = true
            left join system.sys_category religion on p.religion_id = religion.id and religion.is_deleted = false and religion.is_active = true
            left join system.sys_category career on p.career_id = career.id and career.is_deleted = false and career.is_active = true
            left join system.sys_category idDocType on p.id_doc_type = idDocType.id and idDocType.is_deleted = false and idDocType.is_active = true
            left join hms.membership_serial on p.id = membership_serial.customer_id and membership_serial.is_deleted = false
            left join hms.membership_publish on membership_publish.id = membership_serial.membership_publish_id
            left join hms.membership_card on membership_card.id = membership_publish.membership_id and membership_card.is_deleted = false and membership_card.is_active = true
            left join system.sys_administrative_division city on p.province_id = city.id
            left join system.sys_administrative_division ward on p.ward_id = ward.id
            left join hms.attachment att on att.object_id = p.id and att.is_deleted = false
        where p.id = :id
    """, nativeQuery = true
    )
    fun findByIdGeneral(id: UUID): CustomerProjection

    @Query(
        """
       select exists (
            select 1
            from PatientEntity p
            where p.isDeleted = false
            and (coalesce(:#{#request.fullName},null) is null or unaccent(p.fullName) ilike concat('%',lower(unaccent(:#{#request.fullName})),'%'))
            and (coalesce(:#{#request.dateOfBirth},null) is null or p.dateOfBirth = :#{#request.dateOfBirth})
            and (coalesce(:#{#request.gender},null) is null or p.gender = :#{#request.gender})
            and (coalesce(:#{#request.phoneNumber},null) is null or p.phoneNumber = :#{#request.phoneNumber})
            and (coalesce(:#{#request.fullAddress},null) is null or unaccent(p.fullAddress) ilike  concat('%',lower(unaccent(:#{#request.fullAddress})),'%' ) )
       )
    """
    )
    fun isSamePatient(request: IsSamePatientRequest): Boolean

    @Query(
        """
        select p.*,gender.name as genderName
        from hms.patient p
            left join system.sys_category gender on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
        where p.id = :id
    """, nativeQuery = true
    )
    fun findGeneralById(id: UUID): PatientEntityProjection?
    fun findByIdNumIn(idNums: Collection<String>): MutableList<PatientEntity>


}