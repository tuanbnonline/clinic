package vn.vietlife.paymentservice.integration.bank.auth

import vn.vietlife.paymentservice.integration.bank.dto.response.BankToken

interface BankAuthClient {
    fun authenticate(): BankToken
}