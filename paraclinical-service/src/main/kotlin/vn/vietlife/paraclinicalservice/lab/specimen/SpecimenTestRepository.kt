package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.SpecimenTest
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
                AND st.isActive = true AND st.isDeleted = false
        """
    )
    fun findAllByConcatSidAndServiceIdIn(sidServiceIdList: List<String>): List<SpecimenTest>

    @Query("""
        SELECT st FROM SpecimenTest st
            JOIN Specimen s ON st.sid = s.sid AND s.isDeleted = false AND s.isActive = true
            JOIN ServiceResultHeader srh ON s.registerOrderId = srh.registerOrderId AND srh.isActive = true AND srh.isDeleted = false
        WHERE srh.id IN (:serviceResultHeaderIds)
    """)
    fun findAllByServiceResultHeaderIdIn(serviceResultHeaderIds: List<UUID>): List<SpecimenTest>
}
