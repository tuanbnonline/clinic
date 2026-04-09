package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceStructureResponse
import vn.vietlife.adminservice.business.category.entity.ServicePriceStructure
import java.util.*

interface ServicePriceStructureRepository : JpaRepository<ServicePriceStructure, UUID> {
    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceStructureResponse(sps,sph,s,sg)
        from ServicePriceHistory sph
            left join ServicePriceStructure sps on sps.servicePriceDetail = sph.id
            left join Service s on sph.serviceId = s.id and s.isDeleted = false
            left join ServiceGroup sg on s.serviceGroupId = sg.id and sg.isDeleted = false
        where sph.cspId = :cspId
    """
    )
    fun getServicePriceStructureByCspHistory(cspId: UUID): List<ServicePriceStructureResponse>

    @Query(
        """
        select sps
        from ServicePriceStructure sps
            join ServicePriceDetailTemp spt on sps.servicePriceDetail = spt.id and spt.cspId = :cspId
    """
    )
    fun getServicePriceStructureByCspTemp(cspId: UUID): List<ServicePriceStructure>
}