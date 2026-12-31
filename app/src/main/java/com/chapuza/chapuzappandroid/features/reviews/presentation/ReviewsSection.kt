package com.chapuza.chapuzappandroid.features.reviews.presentation

import androidx.compose.material3.HorizontalDivider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.R
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.RatingStars
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ReviewsSection(professionalId: Int, viewModel: ReviewsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val page = (state as? ReviewsUiState.Success)?.reviews?.pagination?.page ?: 1
        viewModel.load(professionalId, page)
    }
    ReviewsContent(state) { viewModel.load(professionalId, it) }
}

@Composable
private fun ReviewsContent(state: ReviewsUiState, onPage: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (state) {
            ReviewsUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            ReviewsUiState.Empty -> Text(stringResource(R.string.reviews_empty))
            is ReviewsUiState.Error -> {
                Text(stringResource(R.string.reviews_error), color = MaterialTheme.colorScheme.error)
                ChapuButton(text = stringResource(R.string.review_retry), onClick = { onPage(state.page) })
            }
            is ReviewsUiState.Success -> {
                val pagination = state.reviews.pagination
                val dateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                    .withZone(ZoneId.systemDefault())
                state.reviews.data.forEachIndexed { index, review ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RatingStars(review.puntuacion.toFloat())
                        Text(
                            dateFormat.format(Instant.parse(review.creadoEn)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    review.comentario?.takeIf { it.isNotBlank() }?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (pagination.totalPages > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(enabled = pagination.page > 1, onClick = { onPage(pagination.page - 1) }) {
                            Text(stringResource(R.string.review_previous))
                        }
                        Text("${pagination.page} / ${pagination.totalPages}")
                        TextButton(
                            enabled = pagination.page < pagination.totalPages,
                            onClick = { onPage(pagination.page + 1) },
                        ) {
                            Text(stringResource(R.string.review_next))
                        }
                    }
                }
            }
        }
    }
}
