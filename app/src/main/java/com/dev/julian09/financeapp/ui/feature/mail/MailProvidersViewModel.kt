package com.dev.julian09.financeapp.ui.feature.mail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.julian09.financeapp.domain.model.MailProvider
import com.dev.julian09.financeapp.domain.model.SessionState
import com.dev.julian09.financeapp.domain.model.gmailFilters
import com.dev.julian09.financeapp.domain.port.TextFiles
import com.dev.julian09.financeapp.domain.usecase.MailProvidersOverview
import com.dev.julian09.financeapp.domain.usecase.ObserveMailProviders
import com.dev.julian09.financeapp.domain.usecase.ObserveSession
import com.dev.julian09.financeapp.domain.usecase.RemoveMailRule
import com.dev.julian09.financeapp.domain.usecase.SaveMailRule
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

/** Hoja · Asociar proveedor (or tarjeta de crédito, when [MailProvider.asksCard]) while it is open. */
data class MailProviderSheet(
    val provider: MailProvider,
    val accountId: UUID? = null,
    /** Digits only, at most 4. */
    val digits: String = "",
    /** Shows «Quitar asociación». */
    val associated: Boolean = false,
) {
    val canSave: Boolean get() = accountId != null && (!provider.asksCard || digits.length == 4)
}

/** Hoja · Importar a Gmail while it is open: every provider, and the sources of the checked ones (all, when it opens). */
data class GmailExportSheet(
    val providers: List<MailProvider>,
    val checked: Set<String> = providers.map { it.source }.toSet(),
) {
    val canExport: Boolean get() = checked.isNotEmpty()

    /** The checked providers, in the sheet's order. */
    val chosen: List<MailProvider> get() = providers.filter { it.source in checked }

    fun toggle(source: String) = copy(checked = if (source in checked) checked - source else checked + source)

    /** «Quitar todos», or «Marcar todos» when none is checked. */
    fun toggleAll() = copy(checked = if (checked.isEmpty()) providers.map { it.source }.toSet() else emptySet())
}

@HiltViewModel
class MailProvidersViewModel
    @Inject
    constructor(
        observe: ObserveMailProviders,
        private val save: SaveMailRule,
        private val remove: RemoveMailRule,
        observeSession: ObserveSession,
        private val files: TextFiles,
    ) : ViewModel() {
        val overview: StateFlow<MailProvidersOverview?> = observe().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

        /** Where Gmail forwards the receipts; without it there is nothing to import into Gmail. */
        val forwardingAddress: StateFlow<String?> =
            observeSession()
                .map { s ->
                    when (s) {
                        is SessionState.Active -> s.user.forwardingAddress
                        is SessionState.Expired -> s.user.forwardingAddress
                        else -> null
                    }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

        private val _gmail = MutableStateFlow<GmailExportSheet?>(null)
        val gmail: StateFlow<GmailExportSheet?> = _gmail.asStateFlow()

        // Built when Exportar XML closes the sheet, written once the save picker returns
        private var pendingFilters: String? = null

        private val _sheet = MutableStateFlow<MailProviderSheet?>(null)
        val sheet: StateFlow<MailProviderSheet?> = _sheet.asStateFlow()

        fun open(provider: MailProvider) {
            val line = overview.value?.lines?.firstOrNull { it.provider == provider } ?: return
            _sheet.value =
                MailProviderSheet(
                    provider,
                    accountId = line.account?.id,
                    digits = line.rule?.lastDigits ?: line.account?.lastDigits.orEmpty(),
                    associated = line.associated,
                )
        }

        /** The digits come from the chosen card, and can still be changed (changes-ui-2.3 §3.4). */
        fun choose(accountId: UUID) =
            _sheet.update { s ->
                val digits =
                    overview.value
                        ?.accounts
                        ?.firstOrNull { it.id == accountId }
                        ?.lastDigits
                s?.copy(accountId = accountId, digits = digits ?: s.digits)
            }

        fun digits(value: String) = _sheet.update { it?.copy(digits = value.filter(Char::isDigit).take(4)) }

        fun dismiss() {
            _sheet.value = null
        }

        fun confirm() {
            val s = _sheet.value ?: return
            val account = s.accountId ?: return
            viewModelScope.launch { if (save(s.provider.source, account, s.digits)) dismiss() }
        }

        fun unlink() {
            val s = _sheet.value ?: return
            viewModelScope.launch {
                remove(s.provider.source)
                dismiss()
            }
        }

        /** Every provider in Proveedores de correo's order (associated first), all checked. */
        fun openGmail() {
            val lines = overview.value?.lines ?: return
            val (linked, unlinked) = lines.partition { it.associated }
            _gmail.value = GmailExportSheet((linked + unlinked).map { it.provider })
        }

        fun toggleGmail(source: String) = _gmail.update { it?.toggle(source) }

        fun toggleAllGmail() = _gmail.update { it?.toggleAll() }

        fun dismissGmail() {
            _gmail.value = null
        }

        /** Exportar XML: builds the filters of the checked providers and closes the sheet; false when there is nothing to export. */
        fun exportGmail(): Boolean {
            val sheet = _gmail.value?.takeIf { it.canExport } ?: return false
            val forwardTo = forwardingAddress.value ?: return false
            pendingFilters = gmailFilters(sheet.chosen, forwardTo)
            _gmail.value = null
            return true
        }

        /** Writes the filters where the save picker pointed ([uri] null = cancelled); false only when the file could not be written. */
        suspend fun saveGmail(uri: String?): Boolean {
            val filters = pendingFilters ?: return true
            pendingFilters = null
            uri ?: return true
            return runCatching { withContext(Dispatchers.IO) { files.write(uri, filters) } }.isSuccess
        }
    }
