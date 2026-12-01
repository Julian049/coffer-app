package com.dev.julian09.financeapp.ui.feature.mail

import com.dev.julian09.financeapp.domain.model.MailProviders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GmailExportSheetTest {
    private val sheet = GmailExportSheet(MailProviders.all)

    @Test
    fun `al abrir todos van marcados`() {
        assertEquals(5, sheet.checked.size)
        assertEquals(MailProviders.all, sheet.chosen)
        assertTrue(sheet.canExport)
    }

    @Test
    fun `desmarcar uno cuenta 4 de 5 y lo deja fuera`() {
        val off = sheet.toggle("UBER")
        assertEquals(4, off.checked.size)
        assertEquals(5, off.providers.size)
        assertFalse(off.chosen.any { it.source == "UBER" })
        assertEquals(sheet, off.toggle("UBER"))
    }

    @Test
    fun `Quitar todos desmarca todo y deshabilita exportar, Marcar todos vuelve a marcarlos`() {
        val none = sheet.toggle("UBER").toggleAll()
        assertTrue(none.checked.isEmpty())
        assertFalse(none.canExport)
        assertEquals(sheet, none.toggleAll())
    }
}
