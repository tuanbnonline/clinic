package vn.vietlife.lisservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.entity.SpecimenTest
import java.util.*

@Repository
interface SpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {
   @Query( """  
        SELECT CONCAT(ls.service_id,ls.parameter_id)
        FROM lis.specimen_test ls
        WHERE ls.barcode @> to_jsonb(ARRAY[:barcode])""", nativeQuery = true)
    fun findAllConcatServiceIdAndParameterIdByBarcode(barcode: String): List<String>
}