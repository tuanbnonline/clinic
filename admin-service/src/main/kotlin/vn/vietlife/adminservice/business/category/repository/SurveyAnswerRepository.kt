package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.SurveyAnswer

interface SurveyAnswerRepository : JpaRepository<SurveyAnswer, Long> {

}