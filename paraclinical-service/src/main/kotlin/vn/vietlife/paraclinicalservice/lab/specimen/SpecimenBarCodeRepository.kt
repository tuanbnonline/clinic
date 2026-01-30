package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.SpecimenBarcode
import java.util.*

@Repository
interface SpecimenBarCodeRepository : JpaRepository<SpecimenBarcode, UUID> {
    fun findAllBySidAndRegisterServiceId(sid: String, registerServiceId: UUID): List<SpecimenBarcode>

    @Query(
        """
            SELECT sb.barcode FROM SpecimenBarcode sb
            WHERE sb.sid = :sid AND sb.registerServiceId = :registerServiceId
            ORDER BY sb.createdAt DESC
            """
    )
    fun findAllBarcodeBySidAndRegisterServiceId(
        sid: String,
        registerServiceId: UUID,
        pageable: Pageable
    ): Page<String>

    fun findAllBySid(sid: String): List<SpecimenBarcode>
}
