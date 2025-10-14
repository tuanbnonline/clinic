package vn.vietlife.sercurity

import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.VerifyActionParam

@Component
class DBSecurityService(val securityJDBCTemplate: SecurityJDBCTemplate) : DataSourceSecurityService {

    override fun verify(param: VerifyActionParam) {
        //Lay Cac Role cua User
        val userSiteRoles = securityJDBCTemplate.findAllRoleIdByUserIdAndSiteId(param.userId, param.siteId)
        if (userSiteRoles.isEmpty())
            throw forbidden

        val roleIds = userSiteRoles.map { it.roleId!! }

        //Lay cac ACTION duoc cap phep cua ROLE tren MENU
        val roleMenuActions = securityJDBCTemplate.findAllActionByMenuIdAndRoleIdIn(param.menuId, roleIds)

        if (roleMenuActions.isEmpty())
            throw forbidden

        val staticActions = param.staticActions.map { it.name }.toSet()

        roleMenuActions.groupBy { it.roleId }.values.forEach {
            val dynamicActions = it.mapNotNull { menuAction -> menuAction.action }.toSet()
            val actions = staticActions - dynamicActions
            //thieu action -> tu choi truy cap
            if (actions.isNotEmpty())
                throw forbidden
        }
    }

}
