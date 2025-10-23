package vn.vietlife.sercurity

import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.VerifyActionParam

@Component
class DatabaseSecurityService(val securityJDBCTemplate: SecurityJDBCTemplate) : DataSourceSecurityService {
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
    override fun verifyByMergeUserMenuAction(param: VerifyActionParam) {
        //Merge cac ACTION duoc cap phep voi Role cua USER tren MENU
        val userRoleMenuActions = securityJDBCTemplate.mergeAllActionByMenuIdAndUserId(param.menuId, param.userId)

        if (userRoleMenuActions.isEmpty())
            throw forbidden

        val dynamicActions = userRoleMenuActions.map { it.actionId }.toSet()

        val allActions = securityJDBCTemplate.findAllActions().associateBy { it.code }

        val actions = param.staticActions.mapNotNull { allActions[it]?.id } - dynamicActions

        val isPermitted = actions.isEmpty()
        if (!isPermitted)
            throw forbidden
    }

}
