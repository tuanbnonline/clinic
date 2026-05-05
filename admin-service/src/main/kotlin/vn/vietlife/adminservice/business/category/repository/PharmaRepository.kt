package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaDTO
import vn.vietlife.adminservice.business.category.entity.Pharma
import java.math.BigDecimal
import java.util.*

interface PharmaRepository : ICategoryHasCodeRepository<Pharma> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaDTO(
            m,mt.name,mg.code,mg.name,c1.name,c2.name,'',c4.name,c5.name,c6.name,c7.name
        ) 
        from Pharma m
            left join PharmaType mt on mt.id = m.pharmaType and mt.isActive = true and mt.isDeleted = false
            left join PharmaGroup mg on mg.id = m.pharmaGroup and mg.isActive = true and mg.isDeleted = false
            left join Category c1 on c1.id = m.manufacturer and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = m.country and c2.isActive = true and c2.isDeleted = false
            
            left join Category c4 on c4.id = m.unitStorageId and c4.isActive = true and c4.isDeleted = false
            left join Category c5 on c5.id = m.unitUseId and c5.isActive = true and c5.isDeleted = false
            left join Category c6 on c6.id = m.dosageFormsId and c6.isActive = true and c6.isDeleted = false
            left join Category c7 on c7.id = m.pharmaPreparation and c7.isActive = true and c7.isDeleted = false
        where (coalesce(:#{#searchModel.code},null) is null or lower(m.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(m.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and m.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaDTO>


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaDTO(
                m,mt.name,mg.code,mg.name,c1.name,c2.name,'',c4.name,c5.name,c6.name,c7.name
        )
        from Pharma m
            left join PharmaType mt on mt.id = m.pharmaType and mt.isActive = true and mt.isDeleted = false
            left join PharmaGroup mg on mg.id = m.pharmaGroup and mg.isActive = true and mg.isDeleted = false
            left join Category c1 on c1.id = m.manufacturer and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = m.country and c2.isActive = true and c2.isDeleted = false
            
            left join Category c4 on c4.id = m.unitStorageId and c4.isActive = true and c4.isDeleted = false
            left join Category c5 on c5.id = m.unitUseId and c5.isActive = true and c5.isDeleted = false
            left join Category c6 on c6.id = m.dosageFormsId and c6.isActive = true and c6.isDeleted = false
            left join Category c7 on c7.id = m.pharmaPreparation and c7.isActive = true and c7.isDeleted = false
        where (coalesce(:#{#search.keyword},null) is null or (
                lower(m.code) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.name) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.strength) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.activePharmaIngredient) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(c5.name) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(mg.name) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.registerNumber) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(c1.name) like concat('%',lower(:#{#search.keyword}),'%') 
            ))
        and (coalesce(:#{#search.isInactive},null) is null or m.isActive != :#{#search.isInactive})
        and (coalesce(:#{#search.pharmaTypeId},null) is null or m.pharmaType = :#{#search.pharmaTypeId})
        and (coalesce(:#{#search.pharmaGroupId},null) is null or m.pharmaGroup = :#{#search.pharmaGroupId})
        and (coalesce(:#{#search.name},null) is null or lower(m.name) like concat('%',lower(:#{#search.name}),'%'))
        and (coalesce(:#{#search.code},null) is null or lower(m.code) like concat('%',lower(:#{#search.code}),'%'))
        and m.isDeleted = false
    """
    )
    fun search(search: SearchPharmaRequestDTO, pageable: Pageable): Page<PharmaDTO>

    @Query(
        """
        SELECT coalesce(ppd.price, 0) FROM Pharma p 
            LEFT JOIN PharmaPriceDetail ppd ON ppd.pharmaId = p.id AND ppd.typePriceId = :priceType
        WHERE p.id = :pharmaId
    """
    )
    fun getPharmaPrice(pharmaId: UUID, priceType: UUID): BigDecimal

    @Query(
        """
        select upper(p.code)
        from Pharma p
        where upper(p.code) like concat(upper(:code),'%')
        and p.isDeleted = false
        order by p.code asc
    """
    )
    fun getListCodeExistsByCode(code: String): List<String>

    @Query(
        """select (count(p) > 0) from Pharma p
            where p.code = :code and p.isActive = :isActive and p.isDeleted = :isDeleted
        """
    )
    fun existsByCodeAndIsActiveAndIsDeleted(
        @Param("code") code: String,
        @Param("isActive") isActive: Boolean = true,
        @Param("isDeleted") isDeleted: Boolean = false,
    ): Boolean

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaDTO(m, unitUse.name,ptype)
        from Pharma m
            left join Category unitUse on m.unitUseId = unitUse.id and unitUse.isDeleted = false 
            left join PharmaGroup group on group.id = m.pharmaGroup and group.isDeleted = false 
            left join PharmaType ptype on ptype.id = group.pharmaTypeId and ptype.isDeleted = false
        where (coalesce(:#{#search.keyword},null) is null or (
                lower(m.code) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.name) like concat('%',lower(:#{#search.keyword}),'%') 
            ))
        and (coalesce(:#{#search.id},null) is null or m.id = :#{#search.id})
        and (coalesce(:#{#search.name},null) is null or lower(m.name) like concat('%',lower(:#{#search.name}),'%'))
        and (coalesce(:#{#search.activePharmaIngredient},null) is null or lower(m.activePharmaIngredient) like concat('%',lower(:#{#search.activePharmaIngredient}),'%'))
        and (coalesce(:#{#search.strength},null) is null or lower(m.strength) like concat('%',lower(:#{#search.activePharmaIngredient}),'%'))
        and (coalesce(:#{#search.code},null) is null or lower(m.code) like concat('%',lower(:#{#search.code}),'%'))
        and (coalesce(:#{#search.pharmaTypeId},null) is null or m.pharmaType = :#{#search.pharmaTypeId})
        and (coalesce(:#{#search.pharmaGroupId},null) is null or m.pharmaGroup = :#{#search.pharmaGroupId})
        and m.isActive = true
        and m.isDeleted = false
    """
    )
    fun searchSimple(search: SearchPharmaRequestDTO, pageable: Pageable): Page<PharmaDTO>
    fun findByIsActiveTrueAndIsDeletedFalse(): List<Pharma>

    fun findAllByCodeInAndIsDeletedFalseAndIsActiveTrue(codes: Collection<String>): List<Pharma>

    fun findAllByIdInAndIsDeletedFalseAndIsActiveTrue(ids: Collection<UUID>): List<Pharma>

    @Query(
        """
            SELECT new vn.vietlife.adminservice.business.category.dto.response.PharmaDTO(
                p.id, p.code, p.name
            )
            FROM Pharma p
            WHERE (:codes IS NULL OR p.code IN (:codes))
              AND (:names IS NULL OR p.name IN (:names))
              AND p.isDeleted = false
              AND p.isActive = true
        """
    )
    fun findByCodeInAndNameIn(
        @Param("codes") codes: Collection<String>? = null,
        @Param("names") names: Collection<String>? = null,
    ): List<PharmaDTO>

}