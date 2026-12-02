package com.louis.tham.financetracker.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.louis.tham.financetracker.R
import com.louis.tham.financetracker.core.models.constants.TransactionType
import com.louis.tham.financetracker.core.models.entity.TransactionEntity
import com.louis.tham.financetracker.core.mvi.contracts.TransactionDetailIntent
import com.louis.tham.financetracker.core.mvi.viewmodels.TransactionDetailViewModel
import com.louis.tham.financetracker.ui.theme.FinanceCanvas
import com.louis.tham.financetracker.ui.theme.FinanceTrackerTheme
import com.louis.tham.financetracker.ui.theme.expense
import com.louis.tham.financetracker.ui.theme.income
import java.util.Locale

@Composable
fun TransactionDetailScreen(
    viewModel: TransactionDetailViewModel = hiltViewModel(),
    transactionId: String,
    onNavigateBack: () -> Unit,
) {
    val transaction by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.sendIntent(TransactionDetailIntent.OnGetTransactionById(transactionId))
    }
    TransactionDetailContent(transaction.transaction, onNavigateBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailContent(
    transaction: TransactionEntity,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        containerColor = FinanceCanvas,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.transaction_detail), fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            val isIncome = transaction.type == TransactionType.INCOME.name
            val amountColor = if (isIncome) MaterialTheme.colorScheme.income else MaterialTheme.colorScheme.expense
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = .14f), modifier = Modifier.size(60.dp)) {
                        Icon(mapCategoryToIcon(transaction.category), contentDescription = null, tint = Color.White, modifier = Modifier.padding(15.dp))
                    }
                    Text(if (isIncome) "INCOME" else "EXPENSE", color = Color.White.copy(alpha = .72f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp))
                    Text("${if (isIncome) "+" else "−"}RM ${String.format(Locale.US, "%.2f", transaction.amount)}", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    Text(transaction.title, color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Transaction information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
                    DetailRow(R.drawable.ic_transaction_id, stringResource(R.string.transaction_id), transaction.id.toString())
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
                    DetailRow(R.drawable.ic_date, stringResource(R.string.date_time), transaction.date)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
                    DetailRow(R.drawable.ic_category, stringResource(R.string.category), transaction.category)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
                    DetailRow(R.drawable.ic_note, stringResource(R.string.note), transaction.note.ifBlank { "No note added" })
                }
            }
            Spacer(Modifier.weight(1f))
            FilledTonalButton(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp).height(45.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.close))
            }
        }
    }
}

@Composable
private fun DetailRow(icon: Int, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(40.dp)) {
            Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(11.dp))
        }
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value.ifBlank { "—" }, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionDetailPreview() {
    FinanceTrackerTheme {
        TransactionDetailContent(
            TransactionEntity(),
            onNavigateBack = {}
        )
    }
}
