package com.dev.julian09.financeapp.di

import com.dev.julian09.financeapp.data.clock.SystemClock
import com.dev.julian09.financeapp.data.importing.ImportSchedulerImpl
import com.dev.julian09.financeapp.data.io.ContentCsvFiles
import com.dev.julian09.financeapp.data.io.ContentTextFiles
import com.dev.julian09.financeapp.data.local.RoomLocalDataEraser
import com.dev.julian09.financeapp.data.push.FirebasePushTokens
import com.dev.julian09.financeapp.data.reminder.NotificationPublisher
import com.dev.julian09.financeapp.data.reminder.ReminderSchedulerImpl
import com.dev.julian09.financeapp.data.repository.AccountRepositoryImpl
import com.dev.julian09.financeapp.data.repository.AuthRepositoryImpl
import com.dev.julian09.financeapp.data.repository.CardRepositoryImpl
import com.dev.julian09.financeapp.data.repository.CategoryRepositoryImpl
import com.dev.julian09.financeapp.data.repository.ChangeLogRepositoryImpl
import com.dev.julian09.financeapp.data.repository.DraftRepositoryImpl
import com.dev.julian09.financeapp.data.repository.DraftRuleRepositoryImpl
import com.dev.julian09.financeapp.data.repository.LoanRepositoryImpl
import com.dev.julian09.financeapp.data.repository.MailRuleRepositoryImpl
import com.dev.julian09.financeapp.data.repository.RecurringRepositoryImpl
import com.dev.julian09.financeapp.data.repository.ServerStatusRepositoryImpl
import com.dev.julian09.financeapp.data.repository.SettingsRepositoryImpl
import com.dev.julian09.financeapp.data.repository.TagRepositoryImpl
import com.dev.julian09.financeapp.data.repository.TransactionRepositoryImpl
import com.dev.julian09.financeapp.data.session.SharedPrefsCalendarAccountsStore
import com.dev.julian09.financeapp.data.session.SharedPrefsLegalConsentStore
import com.dev.julian09.financeapp.data.sync.SyncSchedulerImpl
import com.dev.julian09.financeapp.domain.port.AccountRepository
import com.dev.julian09.financeapp.domain.port.AuthRepository
import com.dev.julian09.financeapp.domain.port.CalendarAccountsStore
import com.dev.julian09.financeapp.domain.port.CardRepository
import com.dev.julian09.financeapp.domain.port.CategoryRepository
import com.dev.julian09.financeapp.domain.port.ChangeLogRepository
import com.dev.julian09.financeapp.domain.port.Clock
import com.dev.julian09.financeapp.domain.port.CsvFiles
import com.dev.julian09.financeapp.domain.port.DraftRepository
import com.dev.julian09.financeapp.domain.port.DraftRuleRepository
import com.dev.julian09.financeapp.domain.port.ImportScheduler
import com.dev.julian09.financeapp.domain.port.LegalConsentStore
import com.dev.julian09.financeapp.domain.port.LoanRepository
import com.dev.julian09.financeapp.domain.port.LocalDataEraser
import com.dev.julian09.financeapp.domain.port.MailRuleRepository
import com.dev.julian09.financeapp.domain.port.PushTokens
import com.dev.julian09.financeapp.domain.port.RecurringRepository
import com.dev.julian09.financeapp.domain.port.ReminderNotifier
import com.dev.julian09.financeapp.domain.port.ReminderScheduler
import com.dev.julian09.financeapp.domain.port.ServerStatusRepository
import com.dev.julian09.financeapp.domain.port.SettingsRepository
import com.dev.julian09.financeapp.domain.port.SyncScheduler
import com.dev.julian09.financeapp.domain.port.TagRepository
import com.dev.julian09.financeapp.domain.port.TextFiles
import com.dev.julian09.financeapp.domain.port.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Binds domain ports to their data implementations. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindClock(impl: SystemClock): Clock

    @Binds
    abstract fun bindDraftPrefs(
        impl: com.dev.julian09.financeapp.data.session.SharedPrefsDraftPrefs,
    ): com.dev.julian09.financeapp.domain.port.DraftPrefs

    @Binds
    abstract fun bindNetBalancePrefs(
        impl: com.dev.julian09.financeapp.data.session.SharedPrefsNetBalancePrefs,
    ): com.dev.julian09.financeapp.domain.port.NetBalancePrefs

    @Binds
    abstract fun bindCalendarAccountsStore(impl: SharedPrefsCalendarAccountsStore): CalendarAccountsStore

    @Binds
    abstract fun bindLegalConsentStore(impl: SharedPrefsLegalConsentStore): LegalConsentStore

    @Binds
    abstract fun bindLocalDataEraser(impl: RoomLocalDataEraser): LocalDataEraser

    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindServerStatus(impl: ServerStatusRepositoryImpl): ServerStatusRepository

    @Binds
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    @Binds
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds
    abstract fun bindTagRepository(impl: TagRepositoryImpl): TagRepository

    @Binds
    abstract fun bindDraftRepository(impl: DraftRepositoryImpl): DraftRepository

    @Binds
    abstract fun bindMailRuleRepository(impl: MailRuleRepositoryImpl): MailRuleRepository

    @Binds
    abstract fun bindDraftRuleRepository(impl: DraftRuleRepositoryImpl): DraftRuleRepository

    @Binds
    abstract fun bindChangeLogRepository(impl: ChangeLogRepositoryImpl): ChangeLogRepository

    @Binds
    abstract fun bindRecurringRepository(impl: RecurringRepositoryImpl): RecurringRepository

    @Binds
    abstract fun bindCardRepository(impl: CardRepositoryImpl): CardRepository

    @Binds
    abstract fun bindLoanRepository(impl: LoanRepositoryImpl): LoanRepository

    @Binds
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    abstract fun bindReminderNotifier(impl: NotificationPublisher): ReminderNotifier

    @Binds
    abstract fun bindReminderScheduler(impl: ReminderSchedulerImpl): ReminderScheduler

    @Binds
    abstract fun bindPushTokens(impl: FirebasePushTokens): PushTokens

    @Binds
    abstract fun bindCsvFiles(impl: ContentCsvFiles): CsvFiles

    @Binds
    abstract fun bindTextFiles(impl: ContentTextFiles): TextFiles

    @Binds
    abstract fun bindImportScheduler(impl: ImportSchedulerImpl): ImportScheduler

    @Binds
    abstract fun bindSyncScheduler(impl: SyncSchedulerImpl): SyncScheduler
}
