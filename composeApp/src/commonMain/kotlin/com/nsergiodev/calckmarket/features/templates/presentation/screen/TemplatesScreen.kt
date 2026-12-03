package com.nsergiodev.calckmarket.features.templates.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nsergiodev.calckmarket.features.templates.presentation.component.TemplateCard
import com.nsergiodev.calckmarket.features.templates.presentation.viewmodel.TemplatesViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TemplatesScreen(
    onNavigateToCreateTemplate: () -> Unit,
    onNavigateToEditTemplate: (templateId: String) -> Unit,
    onNavigateToAddProduct: () -> Unit,
    viewModel: TemplatesViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    uiState.pendingTemplateToUse?.let { template ->
        AlertDialog(
            onDismissRequest = viewModel::onDismissReplaceDraftDialog,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Tienes una compra en progreso",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Si usas la plantilla \"${template.name}\", se reemplazará tu canasta en progreso actual. ¿Deseas continuar?"
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.onConfirmReplaceDraft(onNavigateToAddProduct) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Usar plantilla", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissReplaceDraftDialog) {
                    Text("Cancelar")
                }
            }
        )
    }

    uiState.templateToDelete?.let { template ->
        AlertDialog(
            onDismissRequest = viewModel::onDismissDeleteDialog,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Eliminar plantilla",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("¿Seguro que quieres eliminar la plantilla \"${template.name}\"?")
            },
            confirmButton = {
                Button(
                    onClick = viewModel::onConfirmDeleteTemplate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDeleteDialog) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreateTemplate,
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 78.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Nueva Plantilla"
                    )
                },
                text = {
                    Text(
                        text = "Nueva Plantilla",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Plantillas",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Reutiliza tus listas de mercado con checklist",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.availableTags.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedTag == null,
                            onClick = { viewModel.onSelectTag(null) },
                            label = { Text("Todas") }
                        )
                    }
                    items(uiState.availableTags) { tag ->
                        FilterChip(
                            selected = uiState.selectedTag.equals(tag, ignoreCase = true),
                            onClick = { viewModel.onSelectTag(tag) },
                            label = { Text(tag) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            val templates = uiState.filteredTemplates
            if (templates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmarks,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (uiState.selectedTag == null) {
                                "Aún no tienes plantillas"
                            } else {
                                "Sin plantillas con el tag \"${uiState.selectedTag}\""
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Crea una plantilla desde cero o guarda cualquiera de tus compras anteriores para retomarla con checklist.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 170.dp)
                ) {
                    items(
                        items = templates,
                        key = { it.id }
                    ) { template ->
                        TemplateCard(
                            template = template,
                            onUseClick = {
                                viewModel.onUseTemplateClicked(
                                    template = template,
                                    onReadyToNavigate = onNavigateToAddProduct
                                )
                            },
                            onEditClick = { onNavigateToEditTemplate(template.id) },
                            onDeleteClick = { viewModel.onRequestDeleteTemplate(template) }
                        )
                    }
                }
            }
        }
    }
}
