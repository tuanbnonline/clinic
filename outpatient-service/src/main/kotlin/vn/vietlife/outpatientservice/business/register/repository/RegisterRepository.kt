package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterCategoryDTO
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterResponse
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity


interface RegisterRepository : JpaRepository<RegisterEntity, Long> {

    @Query(
        """
        select 
            r.code as registerCode,
            p.code as patientCode,
            p.full_name as fullName,
            c.name as gender,
            p.date_of_birth as dateOfBirth,
            r.register_date as registerDate,
            p.address as address,
            r.create_by as createBy
        from hms.his_register r
            join hms.his_patient p on r.patient_id = p.id
            left join system.sys_category c on p.gender = c.id and c.is_deleted = false and c.is_active = true
        where 
            (coalesce(:#{#searchModel.fullName},null) is null or p.full_name like concat('%',lower(:#{#searchModel.fullName}),'%') )
        and (coalesce(:#{#searchModel.registerCode},null) is null or r.code like concat('%',lower(:#{#searchModel.registerCode}),'%') )
        and (coalesce(:#{#searchModel.patientCode},null) is null or p.code like concat('%',lower(:#{#searchModel.patientCode}),'%') )
        and (coalesce(:#{#searchModel.registerDateFromDate},null) is null or r.register_date >= :#{#searchModel.registerDateFromDate} )
        and (coalesce(:#{#searchModel.registerDateToDate},null) is null or r.register_date <= :#{#searchModel.registerDateToDate} )
        and (coalesce(:#{#searchModel.statusId},null) is null or r.status_id = :#{#searchModel.statusId} )
        and r.is_deleted = false
        and r.is_active = true
        and p.is_deleted = false
        and p.is_active = true
    """,
        nativeQuery = true
    )
    fun search(
        searchModel: RegisterSearchModel,
        pageable: Pageable
    ): Page<RegisterResponse>

    fun findByCodeLikeIgnoreCase(code: String): List<RegisterCategoryDTO>
}