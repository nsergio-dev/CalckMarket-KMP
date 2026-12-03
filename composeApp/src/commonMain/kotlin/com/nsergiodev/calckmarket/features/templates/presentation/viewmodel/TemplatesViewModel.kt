package com.nsergiodev.calckmarket.features.templates.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nsergiodev.calckmarket.features.home.domain.model.Buy
import com.nsergiodev.calckmarket.features.home.domain.usecase.GetInProgressBuyUseCase
import com.nsergiodev.calckmarket.features.templates.domain.model.Template
import com.nsergiodev.calckmarket.features.templates.domain.usecase.DeleteTemplateUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.GetTemplatesUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.StartBuyFromTemplateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemplatesUiState(
    val templates: List<Template> = emptyList(),
    val selectedTag: String? = null,
    val availableTags: List<String> = emptyList(),
    val inProgressBuy: Buy? = null,
    val pendingTemplateToUse: Template? = null,
    val templateToDelete: Template? = null
) {
    val filteredTemplates: List<Template>
        get() = if (selectedTag == null) {
            templates
        } else {
            templates.filter { it.tag.equals(selectedTag, ignoreCase = true) }
        }
}

private data class TemplatesLocalState(
    val selectedTag: String? = null,
    val pendingTemplateToUse: Template? = null,
    val templateToDelete: Template? = null
)

class TemplatesViewModel(
    getTemplatesUseCase: GetTemplatesUseCase,
    getInProgressBuyUseCase: GetInProgressBuyUseCase,
    private val startBuyFromTemplateUseCase: StartBuyFromTemplateUseCase,
    private val deleteTemplateUseCase: DeleteTemplateUseCase
) : ViewModel() {

    private val _localState = MutableStateFlow(TemplatesLocalState())

    val uiState: StateFlow<TemplatesUiState> = combine(
        getTemplatesUseCase(),
        getInProgressBuyUseCase(),
        _localState
    ) { templates, inProgressBuy, local ->
        val tags = templates
            .map { it.tag.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sorted()

        val validSelectedTag = local.selectedTag?.takeIf { selected ->
            tags.any { it.equals(selected, ignoreCase = true) }
        }

        TemplatesUiState(
            templates = templates,
            selectedTag = validSelectedTag,
            availableTags = tags,
            inProgressBuy = inProgressBuy,
            pendingTemplateToUse = local.pendingTemplateToUse,
            templateToDelete = local.templateToDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TemplatesUiState()
    )

    fun onSelectTag(tag: String?) {
        _localState.update { it.copy(selectedTag = tag) }
    }

    fun onUseTemplateClicked(template: Template, onReadyToNavigate: () -> Unit) {
        if (uiState.value.inProgressBuy != null) {
            _localState.update { it.copy(pendingTemplateToUse = template) }
        } else {
            startTemplate(template, onReadyToNavigate)
        }
    }

    fun onConfirmReplaceDraft(onReadyToNavigate: () -> Unit) {
        val template = _localState.value.pendingTemplateToUse ?: return
        _localState.update { it.copy(pendingTemplateToUse = null) }
        startTemplate(template, onReadyToNavigate)
    }

    fun onDismissReplaceDraftDialog() {
        _localState.update { it.copy(pendingTemplateToUse = null) }
    }

    fun onRequestDeleteTemplate(template: Template) {
        _localState.update { it.copy(templateToDelete = template) }
    }

    fun onConfirmDeleteTemplate() {
        val target = _localState.value.templateToDelete ?: return
        _localState.update { it.copy(templateToDelete = null) }
        viewModelScope.launch {
            deleteTemplateUseCase(target.id)
        }
    }

    fun onDismissDeleteDialog() {
        _localState.update { it.copy(templateToDelete = null) }
    }

    private fun startTemplate(template: Template, onReadyToNavigate: () -> Unit) {
        viewModelScope.launch {
            startBuyFromTemplateUseCase(template)
            onReadyToNavigate()
        }
    }
}
