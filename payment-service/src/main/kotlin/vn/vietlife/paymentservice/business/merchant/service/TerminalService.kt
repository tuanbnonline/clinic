package vn.vietlife.paymentservice.business.merchant.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.merchant.dto.request.SearchTerminal
import vn.vietlife.paymentservice.business.merchant.entity.Terminal
import vn.vietlife.paymentservice.business.merchant.repository.TerminalRepository
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.terminal.BankTerminalClientFactory
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalNonOTPFeignRequest
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalsNonOTPFeignRequest
import vn.vietlife.paymentservice.integration.mb.dto.response.MBBaseResponse
import vn.vietlife.paymentservice.integration.mb.dto.response.MBSyncTerminalsResponse
import vn.vietlife.paymentservice.integration.mb.dto.response.MBTerminalsResponse
import java.util.*


@Service
class TerminalService(
    private val terminalRepository: TerminalRepository,
    private val bankTerminalClientFactory: BankTerminalClientFactory,
    private val encryptService: EncryptService,
    private val modelMapper: ModelMapper,
) {
    fun getTerminalByIdAndStatus(bankType: BankType = BankType.MB, id: UUID, status: Number): Terminal {
        return terminalRepository.findByIdAndStatus(id, status) ?: throw RuntimeException("Không tìm thấy terminal với id: $id")
    }

    fun getTerminalByTerminalIdAndStatus(bankType: BankType = BankType.MB, terminal: String, status: Number): Terminal {
        return terminalRepository.findByTerminalIdAndStatus(terminal, status)
            ?: throw RuntimeException("Không tìm thấy terminal với terminalId: $terminal")
    }

    //TODO: todo
//    fun deactiveTerminal(bankType: BankType = BankType.MB, id: UUID) {
//        getTerminalByIdAndStatus(bankType, id, 1).apply {
//            this.status = 0
//        }.also {
//            updateTerminal(bankType, it.terminalId!!, it)
//        }
//    }

    fun search(searchTerminal: SearchTerminal, pageable: Pageable): Page<Terminal> {
        return terminalRepository.search(searchTerminal, pageable)
    }

    fun syncTerminalToHis(bankType: BankType = BankType.MB): Any {
        //Save toDB
        val response = bankTerminalClientFactory.get(bankType).listTerminal(
        ) as MBBaseResponse<MBTerminalsResponse>
        if (response.errorCode == "000") {
            val terminals = response.data?.terminals ?: listOf()
            terminals.forEach { terminal ->
                terminalRepository.findByTerminalIdAndStatus(
                    terminal.terminalId,
                    1
                )?.apply {
                    modelMapper.map(terminal, this)
                    terminalRepository.save(this)
                }
            }
            return "Sync ok"
        }

        return "Sync failed"
    }

    fun createTerminal(bankType: BankType = BankType.MB, request: MBSyncTerminalNonOTPFeignRequest): Any {
        val payload = MBSyncTerminalsNonOTPFeignRequest(
            terminals = listOf(request.apply {
                bankAccountNumber = request.bankAccountNumber?.let { encryptBankNumber(it) }
            })
        )

        val response =
            bankTerminalClientFactory.get(bankType).syncTerminal(payload) as MBBaseResponse<MBSyncTerminalsResponse>
        val terminal = response.data?.result?.first()!!
        if (response.errorCode == "000" && terminal.syncStatus == "create_ok") {
            return terminalRepository.save(
                Terminal(request)
                    .apply {
                        terminalId = terminal.terminalId
                    }
            )
        } else {
            throw Exception("Không đồng bộ được terminal sang MB bank")
        }

    }

    fun updateTerminal(
        bankType: BankType = BankType.MB,
        terminalId: String,
        request: MBSyncTerminalNonOTPFeignRequest,
    ): Terminal? {
        val payload = MBSyncTerminalsNonOTPFeignRequest(
            terminals = listOf(request.apply {
                this.terminalId = terminalId
                this.bankAccountNumber = request.bankAccountNumber?.let { encryptBankNumber(it) }
            })
        )
        val response =
            bankTerminalClientFactory.get(bankType).syncTerminal(payload) as MBBaseResponse<MBSyncTerminalsResponse>
        val terminal = response.data?.result?.first()!!
        if (response.errorCode == "000" && terminal.syncStatus == "update_ok") {
            return terminalRepository.findByTerminalIdAndStatus(terminal.terminalId, 1)?.apply {
                modelMapper.map(terminal, this)
                terminalRepository.save(this)
            }
        } else {
            throw Exception("Không đồng bộ được terminal sang MB bank")
        }
    }

    fun encryptBankNumber(bankNumber: String): String? {
        return encryptService.encrypte(bankNumber)
    }
}