package vn.vietlife.sercurity.service

import org.springframework.stereotype.Component
import vn.vietlife.sercurity.SecurityJDBCClient
import vn.vietlife.sercurity.VerifyActionParam

@Component
class DatabaseSecurityService(val securityJDBCClient: SecurityJDBCClient) : DataSourceSecurityService {
    //Check theo Role
//    fun verifyByRoleAction(param: VerifyActionParam) {
//        //Lay Cac Role cua User
//        val userSiteRoles = securityJDBCTemplate.findAllRoleIdByUserIdAndSiteId(param.userId, param.siteId)
//        if (userSiteRoles.isEmpty())
//            throw forbidden
//
//        val roleIds = userSiteRoles.map { it.roleId!! }
//
//        //Lay cac ACTION duoc cap phep cua ROLE tren MENU
//        val roleMenuActions = securityJDBCTemplate.findAllActionByMenuIdAndRoleIdIn(param.menuId, roleIds)
//
//        if (roleMenuActions.isEmpty())
//            throw forbidden
//
//        val isPermitted = roleMenuActions.groupBy { it.roleId }.values.any {
//            val dynamicActions = it.mapNotNull { menuAction -> menuAction.actionId }.toSet()
//            val actions = param.staticActionIds - dynamicActions
//            return@any actions.isEmpty()
//        }
//        if (!isPermitted)
//            throw forbidden
//    }

    //Check theo Merge Action
    override fun verifyByMergeUserMenuAction(param: VerifyActionParam): Boolean {
        //Merge cac ACTION duoc cap phep voi Role cua USER tren MENU
        val userRoleMenuActions =
            securityJDBCClient.mergeAllActionByMenuIdAndUserId(param.menuId, param.userId, param.siteId)

        if (userRoleMenuActions.isEmpty())
            return false

        val userActionIds = userRoleMenuActions.mapNotNull { it.actionId }.toSet()

        val allActionsByCode = securityJDBCClient.findAllActions()
            .filter { it.code != null && it.id != null }
            .associateBy { it.code!! }

        val requiredActionIds = param.staticActions.mapNotNull { allActionsByCode[it]?.id }.toSet()
        // If some action codes are unknown -> deny (misconfiguration)
        if (requiredActionIds.size != param.staticActions.size) return false

        return if (param.strict) {
            // strict: must match exactly
            userActionIds == requiredActionIds
        } else {
            // non-strict: must contain all required
            userActionIds.containsAll(requiredActionIds)
        }
    }

}
