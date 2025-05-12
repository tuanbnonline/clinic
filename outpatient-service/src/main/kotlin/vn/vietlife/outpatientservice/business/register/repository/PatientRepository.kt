package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity

interface PatientRepository : JpaRepository<PatientEntity, Long> {


    @Query(
        """
        select p 
        from PatientEntity p
        where (coalesce(:#{#search.pid},null) is null or p.code ilike concat('%',:#{#search.pid},'%'))
        and (coalesce(:#{#search.fullName},null) is null or p.fullName ilike concat('%',:#{#search.fullName},'%'))
        and (coalesce(:#{#search.dateOfBirth},null) is null or p.dateOfBirth = :#{#search.dateOfBirth} )
        and (coalesce(:#{#search.phoneNumber},null) is null or p.phoneNumber ilike concat('%',:#{#search.phoneNumber},'%'))
        and (coalesce(:#{#search.gender},null) is null or p.gender = :#{#search.gender})
        and (coalesce(:#{#search.idNum},null) is null or p.idNum = :#{#search.idNum})
        and p.isActive = true and p.isDeleted = false
    """
    )
    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<PatientEntity>
}