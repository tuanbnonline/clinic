package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest
import java.util.*

@Repository
interface SpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {
    fun findAllBySid(sid: String): List<SpecimenTest>

    @Query(
        """
            FROM SpecimenTest st 
            WHERE st.sid=:sid
            AND COALESCE(CAST(st.serviceId AS string),'')|| COALESCE(CAST(st.parameterId AS string),'') IN :serviceIdParameterIdList
        """
    )
    fun findAllBySidAndConcatServiceIdAndParameterIdIn(
        sid: String,
        serviceIdParameterIdList: List<String>
    ): List<SpecimenTest>

    fun findAllBySidAndServiceId(sid: String, serviceId: UUID): List<SpecimenTest>

    @Query(
        """
            FROM SpecimenTest st 
            WHERE COALESCE(CAST(st.sid AS string),'')|| COALESCE(CAST(st.serviceId AS string),'') IN :sidServiceIdList
        """
    )
    fun findAllByConcatSidAndServiceIdIn(sidServiceIdList: List<String>): List<SpecimenTest>
}
