package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import java.util.*


@Repository
interface ServiceParameterRepository : JpaRepository<ClsServiceParameter, UUID> {


    fun findAllByServiceIdIn(serviceIds: Collection<UUID>, pageable: Pageable): Page<ClsServiceParameter>

    @Query(
        """
        FROM ClsServiceParameter WHERE serviceId = :serviceId
        ORDER BY orderNum ASC NULLS LAST
    """
    )
    fun findAllByServiceIdOrderByOrderNumLastNull(serviceId: UUID, pageable: Pageable): Page<ClsServiceParameter>

    @Modifying
    @Query(
        """
        UPDATE ClsServiceParameter SET isDeleted = TRUE
        WHERE id in :ids
    """
    )
    fun softDeleteAllByIds(ids: List<UUID>)

    @Query(
        """
                SELECT sp
                FROM ClsServiceParameter sp 
                WHERE  sp.serviceId = :serviceId AND sp.parameterCode = :parameterCode
    """
    )
    fun findByServiceIdAndParameterCode(serviceId: UUID, parameterCode: String): Optional<ClsServiceParameter>
}