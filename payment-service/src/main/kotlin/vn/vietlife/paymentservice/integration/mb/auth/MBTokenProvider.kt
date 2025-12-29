package vn.vietlife.paymentservice.integration.mb.auth

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.integration.bank.auth.BankAuthClient
import java.time.Instant

@Component
class MBTokenProvider(
    @param:Qualifier("mbAuth")
    private val authClient: BankAuthClient,
) {

    private var token: String? = null
    private var expiredAt: Instant? = null

    fun getToken(): String {
        if (token == null || expiredAt!!.isBefore(Instant.now())) {
            refresh()
        }
        return token!!
    }

    private fun refresh() {
        val response = authClient.authenticate()
        token = response.tokenType + " " + response.accessToken
        expiredAt = Instant.now().plusSeconds(response.expiredIn)
    }
}