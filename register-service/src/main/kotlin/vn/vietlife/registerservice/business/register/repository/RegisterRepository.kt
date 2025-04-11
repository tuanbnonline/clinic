package vn.vietlife.registerservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.registerservice.business.register.dto.RegisterResponse
import vn.vietlife.registerservice.business.register.dto.RegisterSearchModel
import vn.vietlife.registerservice.business.register.entity.Register

interface RegisterRepository : JpaRepository<Register, Long> {

    @Query(
        """
        select new vn.vietlife.registerservice.business.register.dto.RegisterResponse(r,p,'gender')
        from Register r
            join Patient p on r.patientId = p.id
        where 
            (coalesce(:#{#searchModel.fullName},null) is null or p.fullName like concat('%',lower(:#{#searchModel.fullName}),'%') )
        and (coalesce(:#{#searchModel.registerCode},null) is null or r.code like concat('%',lower(:#{#searchModel.registerCode}),'%') )
        and (coalesce(:#{#searchModel.patientCode},null) is null or p.code like concat('%',lower(:#{#searchModel.patientCode}),'%') )
        and (coalesce(:#{#searchModel.registerDateFromDate},null) is null or r.registerDate >= :#{#searchModel.registerDateFromDate} )
        and (coalesce(:#{#searchModel.registerDateToDate},null) is null or r.registerDate <= :#{#searchModel.registerDateToDate} )
        and (coalesce(:#{#searchModel.statusId},null) is null or r.statusId = :#{#searchModel.statusId} )
        and r.isDeleted = false
        and r.isActive = true
        and p.isDeleted = false
        and p.isActive = true
    """
    )
    fun search(searchModel: RegisterSearchModel, pageable: Pageable): Page<RegisterResponse>
}