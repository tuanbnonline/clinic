package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceClassDTO
import vn.vietlife.adminservice.business.category.entity.ServiceClass

@Repository
interface ServiceClassRepository : ICategoryHasCodeRepository<ServiceClass> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceClassDTO(
            serviceClass,specialty,serviceGroup
        ) 
        from ServiceClass serviceClass
            left join ServiceGroup serviceGroup on serviceClass.serviceGroup = serviceGroup.id and serviceGroup.isActive = true and serviceGroup.isDeleted = false
            left join Category specialty on serviceClass.speciality = specialty.id and specialty.isActive = true and specialty.isDeleted = false
        where
        (coalesce(:#{#searchModel.id},null) is null or serviceClass.id = :#{#searchModel.id})
        and (coalesce(:#{#searchModel.name},null) is null or unaccent(serviceClass.name) ilike concat('%', unaccent(:#{#searchModel.name}), '%'))
        and (coalesce(:#{#searchModel.code},null) is null or unaccent(serviceClass.code) ilike concat('%', unaccent(:#{#searchModel.code}), '%'))
        and (:#{#searchModel.codes.isEmpty()} = TRUE OR serviceClass.code IN :#{#searchModel.codes})
        and (coalesce(:#{#searchModel.isActive},null) is null or serviceClass.isActive = :#{#searchModel.isActive})
        and serviceClass.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceClassDTO>

}