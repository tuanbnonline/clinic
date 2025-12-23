package vn.vietlife.mbbank.services.impl

import org.springframework.stereotype.Service
import vn.vietlife.mbbank.services.MBBankService
import vn.vietlife.mbbank.services.feign.MBBankClient

@Service
class MBBankServiceImpl(
    private val mbBankClient: MBBankClient,
) : MBBankService {


    override fun createQrCode() {

    }

}