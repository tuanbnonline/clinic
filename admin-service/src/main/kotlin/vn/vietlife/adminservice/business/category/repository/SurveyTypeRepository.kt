package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.SurveyType

interface SurveyTypeRepository : ICategoryHasCodeRepository<SurveyType> {

    @Query(
        """
        SELECT c
        FROM SurveyType c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SurveyType>


//    @Query(
//        """
//        SELECT new vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO(ag)
//        FROM ActiveIngredient ag
//        WHERE (COALESCE(:#{#search.code}, NULL) IS NULL OR ag.code = :#{#search.code})
//        AND (COALESCE(:#{#search.name}, NULL) IS NULL OR LOWER(ag.name) ILIKE LOWER(CONCAT('%', :#{#search.name}, '%')))
//    """
//    )
//    fun search(search: SearchActiveIngredientRequestDTO, pageable: Pageable): Page<ActiveIngredientDTO>

}