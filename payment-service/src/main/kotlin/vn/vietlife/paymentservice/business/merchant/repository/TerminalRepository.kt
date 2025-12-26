package vn.vietlife.paymentservice.business.merchant.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.paymentservice.business.merchant.dto.request.SearchTerminal
import vn.vietlife.paymentservice.business.merchant.entity.Terminal
import java.util.*

interface TerminalRepository : JpaRepository<Terminal, UUID> {

    @Query("select t from Terminal t where t.id = :id and t.status = :status")
    fun findByIdAndStatus(@Param("id") id: UUID, @Param("status") status: Number?): Terminal?
    fun findByTerminalIdAndStatus(terminalId: String, status: Number?): Terminal?

    @Query(
        """
        select t
        from Terminal t
        where 1=1
        and (coalesce(:#{#searchTerminal.status},null) is null or t.status = :#{#searchTerminal.status} )
    """
    )
    fun search(searchTerminal: SearchTerminal, pageable: Pageable): Page<Terminal>
}