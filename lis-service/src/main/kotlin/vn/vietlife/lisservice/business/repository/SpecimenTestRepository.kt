package vn.vietlife.lisservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.dto.projection.SpecimenTestProjection
import vn.vietlife.lisservice.business.entity.SpecimenTest
import java.util.*

@Repository
interface SpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {
   @Query( """
        SELECT lst.service_id,lst.parameter_id
        FROM lis.specimen_test lst
        WHERE lst.is_executed = TRUE AND lst.barcode @> to_jsonb(ARRAY[:barcode])""", nativeQuery = true)
    fun findAllServiceIdAndParameterIdByBarcode(barcode: String): List<SpecimenTestProjection>
}