package com.nsergiodev.calckmarket.features.templates.presentation.screen

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nsergiodev.calckmarket.core.utils.asCurrency
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.EditProductDialog
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.MarketSelector
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.ProductInputForm
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.ProductItemCard
import com.nsergiodev.calckmarket.features.templates.domain.model.SuggestedTemplateTags
import com.nsergiodev.calckmarket.features.templates.presentation.viewmodel.TemplateEditorViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditorScreen(
    templateId: String?,
    onBackClick: () -> Unit,
    viewModel: TemplateEditorViewModel = koinViewModel { parametersOf(templateId) }
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(templateId) {
        viewModel.loadIfNeeded()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditing) "Editar Plantilla" else "Nueva Plantilla",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.onSaveTemplate(onSaved = onBackClick) }
                    ) {
                        Text(
                            text = "Guardar",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                },
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = viewModel::onNameChanged,
                        label = { Text("Nombre de la plantilla") },
                        placeholder = { Text("Ej: Mercado de diciembre") },
                        isError = uiState.nameError,
                        supportingText = if (uiState.nameError) {
                            { Text("Ingresa un nombre para la plantilla") }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::onDescriptionChanged,
                        label = { Text("Descripción breve (opcional)") },
                        placeholder = { Text("Ej: Mercado mensual en Olímpica") },
                        maxLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Tag / Categoría",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SuggestedTemplateTags.defaults) { suggested ->
                            FilterChip(
                                selected = uiState.tag.equals(suggested, ignoreCase = true),
                                onClick = { viewModel.onTagChanged(suggested) },
                                label = { Text(suggested) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = uiState.tag,
                        onValueChange = viewModel::onTagChanged,
                        label = { Text("Tag personalizado") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                MarketSelector(
                    selectedMarketType = uiState.selectedMarketType,
                    currentMarketName = uiState.marketName,
                    onMarketSelected = { marketType, customName ->
                        viewModel.onMarketSelected(marketType, customName)
                    }
                )
            }

            item {
                ProductInputForm(
                    onAddProduct = { name, price, qty ->
                        viewModel.onAddProduct(name, price, qty)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Productos (${uiState.products.size}) · Est. ${uiState.estimatedTotal.asCurrency()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (uiState.productsError) {
                    Text(
                        text = "Agrega al menos un producto a la plantilla.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            items(
                items = uiState.products,
                key = { it.id }
            ) { product ->
                ProductItemCard(
                    product = product,
                    onIncrement = { viewModel.onIncrementQuantity(product.id) },
                    onDecrement = { viewModel.onDecrementQuantity(product.id) },
                    onEdit = { viewModel.onSetEditingProduct(product) },
                    onRemove = { viewModel.onRemoveProduct(product.id) }
                )
            }
        }

        EditProductDialog(
            product = uiState.editingProduct,
            onDismiss = { viewModel.onSetEditingProduct(null) },
            onConfirm = { updated -> viewModel.onUpdateProduct(updated) }
        )
    }
}
