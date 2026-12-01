package com.dev.julian09.financeapp.domain.model

/** What Importar a Gmail suggests saving the file as. */
const val GMAIL_FILTERS_FILE = "coffer-filtros-gmail.xml"

/**
 * Importar a Gmail: a filter file in Gmail's own export format (Ajustes › Filtros › Importar filtros) that forwards the
 * emails of [providers] to [forwardTo]. One filter per distinct set of senders, so providers sharing their senders (a bank
 * and its credit card) give a single filter. [providers] must not be empty.
 */
fun gmailFilters(
    providers: List<MailProvider>,
    forwardTo: String,
): String {
    require(providers.isNotEmpty()) { "No providers to export" }
    val entries =
        providers.map { it.senders }.distinctBy { it.toSet() }.joinToString("") { senders ->
            """
            |  <entry>
            |    <category term='filter'></category>
            |    <title>Mail Filter</title>
            |    <content></content>
            |    <apps:property name='from' value='${xmlEscape(senders.joinToString(" OR "))}'/>
            |    <apps:property name='forwardTo' value='${xmlEscape(forwardTo)}'/>
            |  </entry>
            |
            """.trimMargin()
        }
    return "<?xml version='1.0' encoding='UTF-8'?>\n" +
        "<feed xmlns='http://www.w3.org/2005/Atom' xmlns:apps='http://schemas.google.com/apps/2006'>\n" +
        "  <title>Mail Filters</title>\n" +
        entries +
        "</feed>\n"
}

private fun xmlEscape(value: String): String =
    value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("'", "&apos;")
        .replace("\"", "&quot;")
