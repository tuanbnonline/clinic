package vn.vietlife.registerservice.business.register.service

import org.springframework.stereotype.Service
import vn.vietlife.registerservice.business.register.repository.RegisterRepository
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@Service
class RegisterService(
    private val registerRepository: RegisterRepository
) {
    fun create()


    //TODO: Find site code
    private fun generateCode(): String {
        val now = LocalDateTime.now(ZoneId.systemDefault())
        val siteCode = "AA"
        val fixCode = "TN"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val numberCode = ""
        return "$siteCode.$fixCode.$dateCode.$numberCode"
    }
}