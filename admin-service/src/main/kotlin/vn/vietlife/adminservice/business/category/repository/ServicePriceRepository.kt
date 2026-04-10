package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceServiceResponse
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import java.util.*

@Repository
interface ServicePriceRepository : ICategoryHasCodeRepository<ServicePrice> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO(sp, s.name,c1.name,c2.name)
        from ServicePrice sp
            left join Site s on sp.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join Category c1 on sp.state = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on sp.priceType = c2.id and c2.isActive = true and c2.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(sp.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(sp.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.siteId},null) is null or sp.siteId = :#{#searchModel.siteId} )
        and (coalesce(:#{#searchModel.alreadyApplied},null) is null 
            or (:#{#searchModel.alreadyApplied} = true and sp.version is not null)
                or (:#{#searchModel.alreadyApplied} = false and sp.version is null)
            )
        and (coalesce(:#{#searchModel.keyword},null) is null 
                or lower(sp.docNum) like concat('%',lower(:#{#searchModel.keyword}),'%')
                or lower(sp.description) like concat('%',lower(:#{#searchModel.keyword}),'%')
            )
        and sp.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceDTO>

    @Query(
        """
        select coalesce(max(sp.version),0)
        from ServicePrice sp
        where sp.isActive = true and sp.isDeleted = false
    """
    )
    fun findCurrentVersion(): Long

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO(
            sp,s.name,state.name,priceType.name
        )
        from ServicePrice sp
            left join Site s on sp.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join Category state on sp.state = sp.id and state.isDeleted = false and state.isActive = true
            left join Category priceType on sp.priceType = priceType.id and priceType.isDeleted = false and priceType.isActive = true
        where sp.id = :id
    """
    )
    fun findByIdDetail(id: UUID): ServicePriceDTO?

    @Query(
        """
        select sp
        from ServicePrice sp
        where sp.siteId = :siteId and sp.priceType = :priceType
        and sp.isActive = :isActive and sp.isDeleted = :isDeleted
    """
    )
    fun findBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
        siteId: UUID,
        priceType: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): List<ServicePrice>

    @Query(
        """
        select coalesce(max(sp.version),0)
        from ServicePrice sp
        where sp.siteId = :siteId and sp.priceType = :priceType 
        and sp.isActive = :isActive and sp.isDeleted = :isDeleted
    """
    )
    fun findCurrentVersionBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
        siteId: UUID,
        priceType: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): Long

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceServiceResponse(
        s,temp.price,sg,st,unit
        )
        from Service s 
            left join (
                select spd.serviceId as serviceId,spd.price as price
                from ServicePriceDetail spd
                join ServicePrice sp on spd.cspId = sp.id and sp.isActive = true and sp.isDeleted = false and sp.siteId = :#{#search.siteId} and sp.priceType = :#{#search.priceTypeId}
            ) temp on s.id = temp.serviceId
            left join ServiceGroup sg on sg.id = s.serviceGroupId 
            left join Category st on st.id = sg.typeId
            left join Category unit on unit.id = s.unit
        where s.isDeleted = false and s.isActive = true
        and (coalesce(:#{#search.serviceGroupId},null) is null or s.serviceGroupId = :#{#search.serviceGroupId})
        and (coalesce(:#{#search.serviceName},null) is null or lower(function('unaccent',s.name)) like  lower(concat('%',function('unaccent',:#{#search.serviceName}),'%') ))
    """, countQuery = """
        select count(1)
        from Service s
        where s.isDeleted = false and s.isActive = true
        and (coalesce(:#{#search.serviceGroupId},null) is null or s.serviceGroupId = :#{#search.serviceGroupId})
        and (coalesce(:#{#search.serviceName},null) is null or lower(function('unaccent',s.name)) like  lower(concat('%',function('unaccent',:#{#search.serviceName}),'%') ))
        """
    )
    fun getAllServices(search: SearchServicePriceDetailRequestDTO): List<ServicePriceServiceResponse>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO(sp, s.name,c1.name,c2.name)
        from ServicePrice sp
            left join Site s on sp.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join Category c1 on sp.state = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on sp.priceType = c2.id and c2.isActive = true and c2.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(sp.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(sp.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.siteId},null) is null or sp.siteId = :#{#searchModel.siteId} )
        and (coalesce(:#{#searchModel.alreadyApplied},null) is null 
            or (:#{#searchModel.alreadyApplied} = true and sp.version is not null)
                or (:#{#searchModel.alreadyApplied} = false and sp.version is null)
            )
        and (coalesce(:#{#searchModel.keyword},null) is null 
                or lower(sp.docNum) like concat('%',lower(:#{#searchModel.keyword}),'%')
                or lower(sp.description) like concat('%',lower(:#{#searchModel.keyword}),'%')
            )
        and sp.isDeleted = false
        AND sp.siteId = :siteIdLogin
    """
    )
    fun searchCommonCustom(siteIdLogin: UUID?, searchModel: SearchModel, pageable: Pageable): Page<ServicePriceDTO>

}