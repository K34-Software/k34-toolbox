package com.k34.toolbox.core.di

import com.k34.toolbox.calendar.bridge.CalendarBridgeImpl
import com.k34.toolbox.calendar.data.CalendarDao
import com.k34.toolbox.calendar.data.CalendarRepositoryImpl
import com.k34.toolbox.calendar.domain.repository.CalendarRepository
import com.k34.toolbox.calendar.domain.usecase.DeleteEvent
import com.k34.toolbox.calendar.domain.usecase.ExportEventsToIcs
import com.k34.toolbox.calendar.domain.usecase.GetEventsForMonth
import com.k34.toolbox.calendar.domain.usecase.SaveEvent
import com.k34.toolbox.calendar.ui.viewmodel.CalendarViewModel
import com.k34.toolbox.core.attachments.AttachmentStorage
import com.k34.toolbox.core.attachments.AttachmentStorageImpl
import com.k34.toolbox.core.attachments.AttachmentsRepository
import com.k34.toolbox.core.attachments.AttachmentsRepositoryImpl
import com.k34.toolbox.core.backup.BackupManager
import com.k34.toolbox.core.bridge.CalendarBridge
import com.k34.toolbox.core.bridge.NotesBridge
import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.DATABASE_FILE_NAME
import com.k34.toolbox.core.db.createDatabase
import com.k34.toolbox.core.settings.AppSettingsRepository
import com.k34.toolbox.core.settings.AppSettingsRepositoryImpl
import com.k34.toolbox.core.ui.viewmodel.SettingsCoreViewModel
import com.k34.toolbox.notes.bridge.NotesBridgeImpl
import com.k34.toolbox.notes.data.NotesDao
import com.k34.toolbox.notes.data.NotesRepositoryImpl
import com.k34.toolbox.notes.domain.repository.NotesRepository
import com.k34.toolbox.notes.domain.usecase.CreateNote
import com.k34.toolbox.notes.domain.usecase.DeleteNote
import com.k34.toolbox.notes.domain.usecase.LinkNoteToEvent
import com.k34.toolbox.notes.domain.usecase.MoveNoteToNotebook
import com.k34.toolbox.notes.domain.usecase.SearchNotes
import com.k34.toolbox.notes.domain.usecase.UpdateNote
import com.k34.toolbox.notes.ui.viewmodel.NotesViewModel
import com.k34.toolbox.budgets.data.BudgetsDao
import com.k34.toolbox.budgets.data.BudgetsRepositoryImpl
import com.k34.toolbox.budgets.domain.repository.BudgetsRepository
import com.k34.toolbox.budgets.domain.usecase.RecalculateBudgetTotals
import com.k34.toolbox.budgets.ui.viewmodel.BudgetsViewModel
import com.k34.toolbox.expenses.data.ExpensesDao
import com.k34.toolbox.expenses.data.ExpensesRepositoryImpl
import com.k34.toolbox.expenses.domain.repository.ExpensesRepository
import com.k34.toolbox.expenses.domain.usecase.CheckBudgetLimitAlerts
import com.k34.toolbox.expenses.domain.usecase.GetMonthlySummary
import com.k34.toolbox.expenses.ui.viewmodel.ExpensesViewModel
import com.k34.toolbox.core.util.appDataFolder
import com.k34.toolbox.core.util.appVersion
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun getAppModule(): Module = module {
    single {
        createDatabase()
    }

    single<AppSettingsRepository> {
        AppSettingsRepositoryImpl(get())
    }

    single {
        val dataFolderPath = getDataFolderPath()
        val dbFilePath = java.io.File(dataFolderPath, DATABASE_FILE_NAME).absolutePath
        BackupManager(get(), dataFolderPath, dbFilePath, appVersion)
    }

    single {
        SettingsCoreViewModel(get(), get())
    }

    single<AttachmentStorage> {
        AttachmentStorageImpl(getDataFolderPath())
    }

    single<AttachmentsRepository> {
        AttachmentsRepositoryImpl(get(), get())
    }

    // Calendar module
    single {
        CalendarDao(get())
    }

    single<CalendarRepository> {
        CalendarRepositoryImpl(get(), get())
    }

    single {
        GetEventsForMonth(get())
    }

    single {
        SaveEvent(get())
    }

    single {
        DeleteEvent(get())
    }

    single {
        ExportEventsToIcs()
    }

    single {
        CalendarViewModel(get(), get(), get(), get(), get(), get())
    }

    single<CalendarBridge> {
        CalendarBridgeImpl(get())
    }

    // Notes module
    single {
        NotesDao()
    }

    single<NotesRepository> {
        NotesRepositoryImpl(get(), get())
    }

    single { CreateNote(get()) }
    single { UpdateNote(get()) }
    single { DeleteNote(get()) }
    single { MoveNoteToNotebook(get()) }
    single { SearchNotes(get()) }
    single { LinkNoteToEvent(get()) }

    single<NotesBridge> {
        NotesBridgeImpl(get())
    }

    single {
        NotesViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get())
    }

    // Budgets module
    single {
        BudgetsDao()
    }

    single<BudgetsRepository> {
        BudgetsRepositoryImpl(get(), get())
    }

    single {
        RecalculateBudgetTotals()
    }

    single {
        BudgetsViewModel(get(), get())
    }

    // Expenses module
    single {
        ExpensesDao()
    }

    single<ExpensesRepository> {
        ExpensesRepositoryImpl(get(), get())
    }

    single {
        GetMonthlySummary()
    }

    single {
        CheckBudgetLimitAlerts()
    }

    single {
        ExpensesViewModel(get(), get(), get())
    }
}

internal fun getDataFolderPath(): String = appDataFolder().absolutePath
