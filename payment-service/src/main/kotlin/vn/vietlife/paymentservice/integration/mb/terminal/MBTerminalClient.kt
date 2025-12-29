package vn.vietlife.paymentservice.integration.mb.terminal

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.terminal.BankTerminalClient
import vn.vietlife.paymentservice.integration.mb.auth.MBTokenProvider
import vn.vietlife.paymentservice.integration.mb.client.MBFeignClient
import vn.vietlife.paymentservice.integration.mb.config.MBProperties
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalsNonOTPFeignRequest
import java.util.*

@Component
@Qualifier("mbTerminal")
class MBTerminalClient(
    private val mbFeignClient: MBFeignClient,
    private val tokenProvider: MBTokenProvider,
    private val props: MBProperties,
) : BankTerminalClient {
    override fun getBankType(): BankType = BankType.MB

    override fun syncTerminal(request: MBSyncTerminalsNonOTPFeignRequest, clientMessageId: UUID): Any {
        return mbFeignClient.syncTerminal(
            authorization = tokenProvider.getToken(),
            secretKey = props.secretKey,
            clientMessageId = clientMessageId,
            username = props.username,
            request = request,
        )
    }

    override fun listTerminal(keyword: String?, pageable: Pageable, clientMessageId: UUID): Any {
        return mbFeignClient.listTerminal(
            authorization = tokenProvider.getToken(),
            secretKey = props.secretKey,
            clientMessageId = clientMessageId,
            username = props.username,
            keyword = keyword,
            page = pageable.pageNumber + 1,
            size = pageable.pageSize,
        )
    }

}