package com.nsergiodev.calckmarket.features.templates.di

import com.nsergiodev.calckmarket.features.templates.data.repository.TemplateRepositoryImpl
import com.nsergiodev.calckmarket.features.templates.domain.repository.TemplateRepository
import com.nsergiodev.calckmarket.features.templates.domain.usecase.DeleteTemplateUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.GetTemplateByIdUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.GetTemplatesUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.SaveBuyAsTemplateUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.SaveTemplateUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.StartBuyFromTemplateUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.SyncTemplateFromPurchaseUseCase
import com.nsergiodev.calckmarket.features.templates.presentation.viewmodel.TemplateEditorViewModel
import com.nsergiodev.calckmarket.features.templates.presentation.viewmodel.TemplatesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val templateModule = module {
    single<TemplateRepository> { TemplateRepositoryImpl(get()) }

    factory { GetTemplatesUseCase(get()) }
    factory { GetTemplateByIdUseCase(get()) }
    factory { SaveTemplateUseCase(get()) }
    factory { DeleteTemplateUseCase(get()) }
    factory { SaveBuyAsTemplateUseCase(get()) }
    factory { StartBuyFromTemplateUseCase(get()) }
    factory { SyncTemplateFromPurchaseUseCase(get()) }

    viewModel { TemplatesViewModel(get(), get(), get(), get()) }
    viewModel { (templateId: String?) -> TemplateEditorViewModel(templateId, get(), get()) }
}
