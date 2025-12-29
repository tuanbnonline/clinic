package vn.vietlife.paymentservice.integration.mb.auth

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.integration.bank.auth.BankAuthClient
import vn.vietlife.paymentservice.integration.bank.dto.response.BankToken
import vn.vietlife.paymentservice.integration.mb.client.MBFeignClient
import vn.vietlife.paymentservice.integration.mb.config.MBProperties
import java.util.*

@Component
@Qualifier("mbAuth")
class MBAuthClient(
    private val mbFeignClient: MBFeignClient,
    private val props: MBProperties,
) : BankAuthClient {
    override fun authenticate(): BankToken {
        val authHeader = basicAuth(props.token.username, props.token.password)

        val res = mbFeignClient.login(
            authorization = authHeader
        )

        return BankToken(
            accessToken = res.accessToken,
            expiredIn = res.expiresIn,
            tokenType = res.tokenType,
        )
    }

    fun basicAuth(username: String, password: String): String {
        val token = "$username:$password"
        val encoded = Base64.getEncoder().encodeToString(token.toByteArray())
        return "Basic $encoded"
    }

}