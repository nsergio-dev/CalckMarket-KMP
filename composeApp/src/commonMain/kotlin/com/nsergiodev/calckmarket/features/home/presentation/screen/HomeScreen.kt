package com.nsergiodev.calckmarket.features.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.nsergiodev.calckmarket.features.home.presentation.component.BuyItemCard
import com.nsergiodev.calckmarket.features.home.presentation.component.DeleteBuyConfirmationDialog
import com.nsergiodev.calckmarket.features.home.presentation.component.DiscardDraftConfirmationDialog
import com.nsergiodev.calckmarket.features.home.presentation.component.DraftChoiceDialog
import com.nsergiodev.calckmarket.features.home.presentation.component.EmptyHistoryView
import com.nsergiodev.calckmarket.features.home.presentation.component.HomeSummaryHeader
import com.nsergiodev.calckmarket.features.home.presentation.component.InProgressBuyCard
import com.nsergiodev.calckmarket.features.home.presentation.viewmodel.HomeViewModel
import com.nsergiodev.calckmarket.features.templates.presentation.component.SaveAsTemplateDialog

@Composable
fun HomeScreen(
    onNavigateToAddProduct: () -> Unit,
    onNavigateToDetail: (buyId: String) -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Dialog when tapping "+ Nueva Compra" while having an in-progress draft
    if (uiState.showDraftChoiceDialog && uiState.inProgressBuy != null) {
        DraftChoiceDialog(
            draftBuy = uiState.inProgressBuy!!,
            onContinue = {
                viewModel.onDismissDraftDialog()
                onNavigateToAddProduct()
            },
            onDiscardAndStartNew = {
                viewModel.onDiscardDraftAndStartNew(onNavigateToAddProduct)
            },
            onDismiss = viewModel::onDismissDraftDialog
        )
    }

    // Dialog for confirming deletion of a completed purchase from history
    uiState.buyToDelete?.let { buy ->
        DeleteBuyConfirmationDialog(
            buy = buy,
            onConfirm = viewModel::onConfirmDeleteBuy,
            onDismiss = viewModel::onDismissDeleteBuyDialog
        )
    }

    // Dialog for confirming discarding of in-progress purchase
    if (uiState.showDiscardDraftDialog && uiState.inProgressBuy != null) {
        DiscardDraftConfirmationDialog(
            draftBuy = uiState.inProgressBuy!!,
            onConfirm = viewModel::onConfirmDiscardDraft,
            onDismiss = viewModel::onDismissDiscardDraftDialog
        )
    }

    // Dialog for saving a completed purchase as a template
    uiState.buyToSaveAsTemplate?.let { buy ->
        SaveAsTemplateDialog(
            buy = buy,
            onConfirm = { name, tag, description ->
                viewModel.onConfirmSaveAsTemplate(name, tag, description)
            },
            onDismiss = viewModel::onDismissSaveAsTemplateDialog
        )
    }

    if (uiState.showTemplateSavedMessage) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissTemplateSavedMessage,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Plantilla Guardada", fontWeight = FontWeight.Bold) },
            text = { Text("Ya puedes encontrarla y reutilizarla desde la pestaña Plantillas.") },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissTemplateSavedMessage) {
                    Text("Aceptar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.onNewPurchaseClicked(onNavigateToAddProduct) },
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 78.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Nueva Compra"
                    )
                },
                text = {
                    Text(
                        text = "Nueva Compra",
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

            // App title / header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CalkMarket 🛒",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Control inteligente de compras",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Summary metrics
            HomeSummaryHeader(
                totalSpent = uiState.totalSpent,
                totalPurchases = uiState.totalPurchases,
                averagePerPurchase = uiState.averagePerPurchase
            )

            Spacer(modifier = Modifier.height(18.dp))

            // In-Progress Buy Card (if any)
            uiState.inProgressBuy?.let { inProgress ->
                InProgressBuyCard(
                    buy = inProgress,
                    onContinue = onNavigateToAddProduct,
                    onDiscard = viewModel::onRequestDiscardDraft
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            Text(
                text = "Historial de Compras",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.buys.isEmpty()) {
                if (uiState.inProgressBuy == null) {
                    EmptyHistoryView(
                        onStartShopping = { viewModel.onNewPurchaseClicked(onNavigateToAddProduct) },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else {
                    Text(
                        text = "Aún no tienes compras finalizadas en el historial.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 170.dp)
                ) {
                    items(
                        items = uiState.buys,
                        key = { it.id }
                    ) { buy ->
                        BuyItemCard(
                            buy = buy,
                            onClick = { onNavigateToDetail(buy.id) },
                            onDelete = { viewModel.onRequestDeleteBuy(buy) },
                            onSaveAsTemplate = { viewModel.onRequestSaveAsTemplate(buy) }
                        )
                    }
                }
            }
        }
    }
}
