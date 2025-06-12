package vn.vietlife.utils.validator.commons.telecomCode

import org.springframework.stereotype.Service

@Service
class TelecomCodeService(
    private val telecomCodeRepository: TelecomCodeRepository
) {

    fun getAllTelecomCodes(): MutableList<TelecomCode> {
        return telecomCodeRepository.findAllByIsActive()
    }

}