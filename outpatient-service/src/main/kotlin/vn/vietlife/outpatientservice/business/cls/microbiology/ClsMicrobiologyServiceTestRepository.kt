package vn.vietlife.outpatientservice.business.cls.microbiology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ClsCytologyServiceTest
import java.util.Optional

@Repository
interface ClsMicrobiologyServiceTestRepository : JpaRepository<ClsCytologyServiceTest, Long> {
    fun findDetailByServiceHeaderId(serviceHeaderId: Long): Optional<ClsCytologyServiceTest>
}