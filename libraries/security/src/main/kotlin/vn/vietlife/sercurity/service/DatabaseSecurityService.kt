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
        val userRoleMenuActions = securityJDBCClient.mergeAllActionByMenuIdAndUserId(param.menuId, param.userId)

        if (userRoleMenuActions.isEmpty())
            return false

        val dynamicActions = userRoleMenuActions.map { it.actionId }.toSet()

        val allActions = securityJDBCClient.findAllActions().associateBy { it.code }

        val actions = param.staticActions.mapNotNull { allActions[it]?.id } - dynamicActions

        val isPermitted = actions.isEmpty()
        return isPermitted
    }

}
