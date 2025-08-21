package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaDTO
import vn.vietlife.adminservice.business.category.entity.Pharma
import java.util.*

interface PharmaRepository : ICategoryHasCodeRepository<Pharma> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.PharmaDTO(
            m,mt.name,mg.code,mg.name,c1.name,c2.name,'',c4.name,c5.name,c6.name,c7.name
        ) 
        FROM Pharma m
            LEFT JOIN PharmaType mt ON mt.id = m.pharmaType AND mt.isActive = true AND mt.isDeleted = false
            LEFT JOIN PharmaGroup mg ON mg.id = m.pharmaGroup AND mg.isActive = true AND mg.isDeleted = false
            LEFT JOIN Category c1 ON c1.id = m.manufacturer AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON c2.id = m.country AND c2.isActive = true AND c2.isDeleted = false
            
            LEFT JOIN Category c4 ON c4.id = m.unitStorageId AND c4.isActive = true AND c4.isDeleted = false
            LEFT JOIN Category c5 ON c5.id = m.unitUseId AND c5.isActive = true AND c5.isDeleted = false
            LEFT JOIN Category c6 ON c6.id = m.dosageFormsId AND c6.isActive = true AND c6.isDeleted = false
            LEFT JOIN Category c7 ON c7.id = m.pharmaPreparation AND c7.isActive = true AND c7.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', m.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', m.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND m.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaDTO>


    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.PharmaDTO(
                m,mt.name,mg.code,mg.name,c1.name,c2.name,'',c4.name,c5.name,c6.name,c7.name
        )
        FROM Pharma m
            LEFT JOIN PharmaType mt ON mt.id = m.pharmaType AND mt.isActive = true AND mt.isDeleted = false
            LEFT JOIN PharmaGroup mg ON mg.id = m.pharmaGroup AND mg.isActive = true AND mg.isDeleted = false
            LEFT JOIN Category c1 ON c1.id = m.manufacturer AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON c2.id = m.country AND c2.isActive = true AND c2.isDeleted = false
            
            LEFT JOIN Category c4 ON c4.id = m.unitStorageId AND c4.isActive = true AND c4.isDeleted = false
            LEFT JOIN Category c5 ON c5.id = m.unitUseId AND c5.isActive = true AND c5.isDeleted = false
            LEFT JOIN Category c6 ON c6.id = m.dosageFormsId AND c6.isActive = true AND c6.isDeleted = false
            LEFT JOIN Category c7 ON c7.id = m.pharmaPreparation AND c7.isActive = true AND c7.isDeleted = false
        WHERE (COALESCE(:#{#search.keyword}, NULL) IS NULL OR (
                FUNCTION('unaccent', m.code) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', m.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', m.strength) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', m.activePharmaIngredient) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', c5.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', mg.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', m.registerNumber) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', c1.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            ))
        AND (COALESCE(:#{#search.isInactive}, NULL) IS NULL OR m.isActive != :#{#search.isInactive})
        AND (COALESCE(:#{#search.pharmaTypeId}, NULL) IS NULL OR m.pharmaType = :#{#search.pharmaTypeId})
        AND (COALESCE(:#{#search.pharmaGroupId}, NULL) IS NULL OR m.pharmaGroup = :#{#search.pharmaGroupId})
        AND (COALESCE(:#{#search.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', m.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.name}, '%')))
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', m.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.code}, '%')))
        AND m.isDeleted = false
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
    fun getPharmaPrice(pharmaId: UUID, priceType: UUID): UUID

    @Query(
        """
        SELECT upper(p.code)
        FROM Pharma p
        WHERE upper(p.code) ILIKE CONCAT(upper(:code), '%')
        AND p.isDeleted = false
        ORDER BY p.code asc
    """
    )
    fun getListCodeExistsByCode(code: String): List<String>

    @Query(
        """SELECT (count(p) > 0) FROM Pharma p
            WHERE p.code = :code AND p.isActive = :isActive AND p.isDeleted = :isDeleted
        """
    )
    fun existsByCodeAndIsActiveAndIsDeleted(
        @Param("code") code: String,
        @Param("isActive") isActive: Boolean = true,
        @Param("isDeleted") isDeleted: Boolean = false,
    ): Boolean

    @Query(
        """
        SELECT m
        FROM Pharma m
        WHERE (COALESCE(:#{#search.keyword}, NULL) IS NULL OR (
                FUNCTION('unaccent', m.code) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%')))
            OR CAST(FUNCTION('unaccent', m.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%'))) 
            ))
        AND (COALESCE(:#{#search.id}, NULL) IS NULL OR m.id = :#{#search.id})
        AND (COALESCE(:#{#search.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', m.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.name}, '%')))
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', m.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.code}, '%')))
        AND (COALESCE(:#{#search.pharmaTypeId}, NULL) IS NULL OR m.pharmaType = :#{#search.pharmaTypeId})
        AND m.isDeleted = false
    """
    )
    fun searchSimple(search: SearchPharmaRequestDTO, pageable: Pageable): Page<Pharma>
}