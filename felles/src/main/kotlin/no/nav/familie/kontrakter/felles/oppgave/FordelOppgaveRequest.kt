package no.nav.familie.kontrakter.felles.oppgave

data class FordelOppgaveRequest(
    val oppgaveId: Long,
    val saksbehandler: String? = null,
    val versjon: Int? = null,
    val endretAvSaksbehandler: String? = null,
)