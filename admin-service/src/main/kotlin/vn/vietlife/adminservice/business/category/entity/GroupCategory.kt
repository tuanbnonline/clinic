package vn.vietlife.adminservice.business.category.entity

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@JsonIgnoreProperties(
    value = [
        "createdAt",
        "createdBy",
        "lastUpdatedAt",
        "lastUpdatedBy"
    ]
)
@Entity
@Table(schema = "system", name = "sys_group_category")
class GroupCategory(
    var parentId: UUID? = null,
) : ACategory(), ICategoryCanDelete