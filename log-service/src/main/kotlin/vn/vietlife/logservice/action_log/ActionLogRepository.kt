package vn.vietlife.logservice.action_log

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.logservice.entity.ActionLog
import java.util.*

@Repository
interface ActionLogRepository : JpaRepository<ActionLog, UUID>
