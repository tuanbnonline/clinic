package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ParacliResultTemplateDetail
import java.util.*

@Repository
interface ParacliResultTemplateDetailRepository : JpaRepository<ParacliResultTemplateDetail, UUID> {
    @Modifying
    @Query("UPDATE ParacliResultTemplateDetail SET isDeleted = TRUE WHERE paracliResultTemplateId=:paracliResultTemplateId")
    fun softDeleteByParacliResultTemplateId(paracliResultTemplateId: UUID)
}