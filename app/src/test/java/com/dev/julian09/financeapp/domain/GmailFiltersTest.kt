package com.dev.julian09.financeapp.domain

import com.dev.julian09.financeapp.domain.model.MailProviderKind
import com.dev.julian09.financeapp.domain.model.MailProviders
import com.dev.julian09.financeapp.domain.model.gmailFilters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GmailFiltersTest {
    private val to = "cuenta+abc123@example.com"

    private fun provider(source: String) = MailProviders.of(source)!!

    private fun entries(xml: String) = Regex("<entry>").findAll(xml).count()

    private fun froms(xml: String) = Regex("name='from' value='([^']*)'").findAll(xml).map { it.groupValues[1] }.toList()

    @Test
    fun `todos los proveedores dan un filtro por remitentes, y Bancolombia y su tarjeta comparten uno`() {
        val xml = gmailFilters(MailProviders.all, to)
        assertEquals(
            listOf(
                "noreply@uber.com",
                "an.notificacionesbancolombia.com OR ayn.notificacionesbancolombia.com",
                "noreply@rappipay.co",
                "noreply@rappicard.co",
            ),
            froms(xml),
        )
        assertEquals(4, xml.split("<apps:property name='forwardTo' value='$to'/>").size - 1)
        assertTrue(xml.startsWith("<?xml version='1.0' encoding='UTF-8'?>\n"))
        assertTrue(xml.contains("<feed xmlns='http://www.w3.org/2005/Atom' xmlns:apps='http://schemas.google.com/apps/2006'>"))
        assertTrue(xml.trimEnd().endsWith("</feed>"))
    }

    @Test
    fun `el archivo tiene el formato de la exportación de Gmail`() {
        val xml = gmailFilters(listOf(provider("UBER")), to)
        assertEquals(
            """
            <?xml version='1.0' encoding='UTF-8'?>
            <feed xmlns='http://www.w3.org/2005/Atom' xmlns:apps='http://schemas.google.com/apps/2006'>
              <title>Mail Filters</title>
              <entry>
                <category term='filter'></category>
                <title>Mail Filter</title>
                <content></content>
                <apps:property name='from' value='noreply@uber.com'/>
                <apps:property name='forwardTo' value='cuenta+abc123@example.com'/>
              </entry>
            </feed>
            
            """.trimIndent(),
            xml,
        )
    }

    @Test
    fun `un subconjunto solo trae los elegidos`() {
        val xml = gmailFilters(listOf(provider("RAPPICARD"), provider("BANCOLOMBIA_TC")), to)
        assertEquals(listOf("noreply@rappicard.co", "an.notificacionesbancolombia.com OR ayn.notificacionesbancolombia.com"), froms(xml))
        assertFalse(xml.contains("uber"))
    }

    @Test
    fun `Bancolombia y su tarjeta juntos dan un solo filtro`() {
        val xml = gmailFilters(listOf(provider("BANCOLOMBIA"), provider("BANCOLOMBIA_TC")), to)
        assertEquals(1, entries(xml))
    }

    @Test
    fun `los valores se escapan para XML`() {
        val odd = provider("UBER").copy(senders = listOf("a&b<c>@x.co", "o'neil\"@y.co"), kind = MailProviderKind.MERCHANT)
        val xml = gmailFilters(listOf(odd), "u&'<>\"@z.co")
        assertTrue(xml.contains("value='a&amp;b&lt;c&gt;@x.co OR o&apos;neil&quot;@y.co'"))
        assertTrue(xml.contains("name='forwardTo' value='u&amp;&apos;&lt;&gt;&quot;@z.co'"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `sin proveedores no hay archivo`() {
        gmailFilters(emptyList(), to)
    }
}
