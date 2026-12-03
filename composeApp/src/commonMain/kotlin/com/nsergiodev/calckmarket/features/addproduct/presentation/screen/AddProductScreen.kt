package com.nsergiodev.calckmarket.features.addproduct.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.EditProductDialog
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.EmptyCartDialog
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.MarketSelector
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.PayDifferenceBottomSheet
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.ProductInputForm
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.ProductItemCard
import com.nsergiodev.calckmarket.features.addproduct.presentation.component.ShoppingBottomBar
import com.nsergiodev.calckmarket.features.addproduct.presentation.viewmodel.AddProductViewModel
import com.nsergiodev.calckmarket.features.addproduct.presentation.viewmodel.ProductSortOrder
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    onBackClick: () -> Unit,
    onPurchaseFinished: (buyId: String) -> Unit,
    viewModel: AddProductViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.isSavedSuccess, uiState.savedBuyId) {
        val buyId = uiState.savedBuyId
        if (uiState.isSavedSuccess && buyId != null) {
            onPurchaseFinished(buyId)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Canasta de Compras",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = uiState.totalItems > 0,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(200)),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(150))
            ) {
                ShoppingBottomBar(
                    totalAmount = uiState.totalAmount,
                    itemCount = uiState.totalItems,
                    onCheckoutClick = {
                        viewModel.onShowPayDifferenceSheet(true)
                    }
                )
            }
        }
    ) { paddingValues ->

        Column(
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
                }
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Supermarket Selector
            MarketSelector(
                selectedMarketType = uiState.selectedMarketType,
                currentMarketName = uiState.marketName,
                onMarketSelected = { marketType, customName ->
                    viewModel.onMarketSelected(marketType, customName)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Input Form Card
            ProductInputForm(
                onAddProduct = { name, price, qty ->
                    viewModel.onAddProduct(name, price, qty)
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Products list header + compact sort picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.isFromTemplate) {
                        "Checklist (${uiState.totalItems}/${uiState.products.size})"
                    } else {
                        "Productos en la canasta (${uiState.totalItems})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )

                if (uiState.products.isNotEmpty()) {
                    var sortMenuExpanded by remember { mutableStateOf(false) }

                    Box {
                        Surface(
                            onClick = { sortMenuExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = "Ordenar productos",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = uiState.sortOrder.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            ProductSortOrder.entries.forEach { option ->
                                val isSelected = option == uiState.sortOrder
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    trailingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        viewModel.onSortOrderSelected(option)
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no has agregado productos a esta compra.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                ) {
                    items(
                        items = uiState.displayedProducts,
                        key = { it.id }
                    ) { product ->
                        ProductItemCard(
                            product = product,
                            onIncrement = { viewModel.onIncrementQuantity(product.id) },
                            onDecrement = { viewModel.onDecrementQuantity(product.id) },
                            onEdit = { viewModel.onSetEditingProduct(product) },
                            onRemove = { viewModel.onRemoveProduct(product.id) },
                            showCheckbox = uiState.isFromTemplate,
                            onToggleChecked = { viewModel.onToggleProductChecked(product.id) }
                        )
                    }
                }
            }
        }

        // Dialogs & Sheets
        EditProductDialog(
            product = uiState.editingProduct,
            onDismiss = { viewModel.onSetEditingProduct(null) },
            onConfirm = { updated -> viewModel.onUpdateProduct(updated) }
        )

        PayDifferenceBottomSheet(
            show = uiState.showPayDifferenceSheet,
            total = uiState.totalAmount,
            onDismiss = { viewModel.onShowPayDifferenceSheet(false) },
            onConfirm = { paidAmount -> viewModel.onCompletePurchase(paidAmount) },
            showUpdateTemplateOption = uiState.isFromTemplate,
            updateTemplateChecked = uiState.updateSourceTemplate,
            onUpdateTemplateChanged = viewModel::onUpdateSourceTemplateChanged
        )

        EmptyCartDialog(
            show = uiState.showEmptyProductsAlert,
            onDismiss = { viewModel.onShowEmptyProductsAlert(false) }
        )
    }
}
