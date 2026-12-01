package com.dev.julian09.financeapp.domain

import com.dev.julian09.financeapp.data.local.LedgerFixture
import com.dev.julian09.financeapp.data.local.entity.SyncState
import com.dev.julian09.financeapp.data.local.entity.TransactionDraftEntity
import com.dev.julian09.financeapp.domain.model.Frequency
import com.dev.julian09.financeapp.domain.model.Money
import com.dev.julian09.financeapp.domain.model.Recurring
import com.dev.julian09.financeapp.domain.model.Transaction
import com.dev.julian09.financeapp.domain.model.TransactionType
import com.dev.julian09.financeapp.domain.usecase.AutoApplyDrafts
import com.dev.julian09.financeapp.domain.usecase.DraftRuleInput
import com.dev.julian09.financeapp.domain.usecase.SaveDraftRule
import com.dev.julian09.financeapp.domain.usecase.SetLastDigits
import com.dev.julian09.financeapp.domain.usecase.SuggestDraft
import com.dev.julian09.financeapp.domain.usecase.TransactionValidator
import com.dev.julian09.financeapp.ui.FakeDraftPrefs
import com.dev.julian09.financeapp.ui.FakeSyncScheduler
import com.dev.julian09.financeapp.ui.draftRecurring
import com.dev.julian09.financeapp.ui.learnRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** An email's draft becomes one movement, even when the push worker and Inicio register it at the same time. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DraftAppliedOnceTest {
    private val f = LedgerFixture()
    private val prefs = FakeDraftPrefs()
    private val sync = FakeSyncScheduler()
    private val dr = draftRecurring(f, prefs, sync)
    private val suggest = SuggestDraft(f.accounts, f.transactions, f.mailRules, prefs, f.draftRules)
    private val validator = TransactionValidator(f.accounts, f.categories)

    private fun auto() = AutoApplyDrafts(f.drafts, suggest, validator, prefs, sync, dr, learnRules(f))

    @After
    fun close() = f.db.close()

    private suspend fun card() = f.account("Tarjeta 4471").also { SetLastDigits(f.accounts, sync)(it, "4471") }

    private suspend fun draft(
        merchant: String,
        pesos: Long,
    ): UUID {
        val id = UUID.randomUUID()
        val at = Instant.parse("2026-10-14T12:00:00Z")
        f.db.drafts().upsert(
            listOf(
                TransactionDraftEntity(
                    id,
                    "BANCOLOMBIA",
                    "EXPENSE",
                    pesos * 10_000,
                    at,
                    merchant,
                    "4471",
                    at,
                    at,
                    syncState = SyncState.SYNCED,
                ),
            ),
        )
        return id
    }

    private suspend fun <T> twice(block: suspend () -> T): List<T> =
        withContext(Dispatchers.Default) { listOf(async { block() }, async { block() }).awaitAll() }

    @Test
    fun twoAutomaticRunsOverTheSameSureDraftRegisterItOnce() =
        runBlocking {
            card()
            SaveDraftRule(f.draftRules, sync)(DraftRuleInput(merchant = "UBER", note = "Uber", categoryId = f.category("Transporte")))
            val id = draft("UBER", 21_300)

            val saved = twice { auto()() }

            assertEquals(1, f.transactions.byDraft(id).size)
            assertEquals(listOf(0, 1), saved.sorted())
        }

    @Test
    fun applyingTheSameDraftTwiceInsertsOnce() =
        runBlocking {
            val acc = card()
            val category = f.category("Mercado")
            val id = draft("TIENDA", 10_000)

            fun movement() =
                Transaction(
                    UUID.randomUUID(),
                    TransactionType.EXPENSE,
                    Money.ofPesos(10_000),
                    f.clock.now(),
                    acc,
                    categoryId = category,
                    draftId = id,
                )

            f.drafts.apply(id, movement())
            f.drafts.apply(id, movement())
            assertEquals(1, f.transactions.byDraft(id).size)
        }

    @Test
    fun twoPaymentsOfTheSameRecurringDraftPayOnce() =
        runBlocking {
            val acc = card()
            val r =
                Recurring(
                    UUID.randomUUID(),
                    "Streaming",
                    Money.ofPesos(30_000),
                    acc,
                    f.category("Suscripciones"),
                    LocalDate.parse("2026-01-14"),
                    Frequency.MONTHLY,
                    LocalDate.parse("2026-10-14"),
                )
            f.recurring.create(r)
            val id = draft("STREAMING", 30_000)

            val paid = twice { dr.pay(id, r.id, acc) }

            assertEquals(1, paid.count { it != null })
            assertEquals(1, f.transactions.byDraft(id).size)
        }
}
