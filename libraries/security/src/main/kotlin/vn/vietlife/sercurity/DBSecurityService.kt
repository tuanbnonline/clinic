package vn.vietlife.sercurity

import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.VerifyActionParam

@Component
class DBSecurityService(val securityJDBCTemplate: SecurityJDBCTemplate) : DataSourceSecurityService {
    //Check theo Merge Action
    override fun verifyByMergeUserMenuAction(param: VerifyActionParam): Boolean {
        //Merge cac ACTION duoc cap phep voi Role cua USER tren MENU
        val userRoleMenuActions = securityJDBCTemplate.mergeAllActionByMenuIdAndUserId(param.menuId, param.userId)

        if (userRoleMenuActions.isEmpty())
            return false

        val dynamicActions = userRoleMenuActions.map { it.action }.toSet()

        val actions = param.staticActions - dynamicActions

        val isPermitted = actions.isEmpty()
        return isPermitted
    }

}
