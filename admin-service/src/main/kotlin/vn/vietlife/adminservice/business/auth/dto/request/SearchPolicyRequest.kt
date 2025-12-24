package vn.vietlife.adminservice.business.auth.dto.request

import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import java.util.*

class SearchPolicyRequest(
    val code: String? = null,
    val name: String? = null,
    val targetResourceId: UUID? = null,
    val targetActionId: UUID? = null,
    val effect: ResourcePolicyEffect? = null,
) {

}