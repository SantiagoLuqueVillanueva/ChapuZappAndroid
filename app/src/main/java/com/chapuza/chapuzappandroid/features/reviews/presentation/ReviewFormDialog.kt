package com.chapuza.chapuzappandroid.features.reviews.presentation

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.R
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.RatingStars
import com.chapuza.chapuzappandroid.core.ui.components.ChapuTextField

@Composable
fun ReviewFormDialog(viewModel: ReviewFormViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val current = state
    if (current == ReviewFormState.Closed) return
    val editing = current as? ReviewFormState.Editing
    AlertDialog(
        onDismissRequest = viewModel::dismiss,
        title = { Text(stringResource(R.string.review_title)) },
        text = {
            when (current) {
                ReviewFormState.Closed -> Unit
                ReviewFormState.Checking -> CircularProgressIndicator()
                ReviewFormState.CheckFailed -> Text(stringResource(R.string.reviews_error))
                ReviewFormState.Reviewed -> Text(stringResource(R.string.review_already))
                ReviewFormState.Sent -> Text(stringResource(R.string.review_sent))
                ReviewFormState.Unavailable -> Text(stringResource(R.string.review_unavailable))
                is ReviewFormState.Editing -> Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RatingStars(
                        rating = current.rating.toFloat(),
                        starSize = 32.dp,
                        onRatingChange = { viewModel.edit(it, current.comment) },
                        enabled = !current.sending,
                    )
                    ChapuTextField(
                        value = current.comment,
                        onValueChange = { viewModel.edit(current.rating, it) },
                        label = stringResource(R.string.review_comment),
                        enabled = !current.sending,
                        singleLine = false,
                    )
                    Text("${current.comment.length} / 1000", style = MaterialTheme.typography.bodySmall)
                    if (current.failed) {
                        Text(stringResource(R.string.review_failed), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            if (editing != null) {
                ChapuButton(
                    text = stringResource(if (editing.sending) R.string.review_sending else R.string.review_send),
                    enabled = editing.canSend,
                    onClick = viewModel::submit,
                )
            } else if (current == ReviewFormState.CheckFailed) {
                ChapuButton(text = stringResource(R.string.review_retry), onClick = viewModel::check)
            }
        },
        dismissButton = {
            TextButton(onClick = viewModel::dismiss, enabled = editing?.sending != true) {
                Text(stringResource(R.string.review_close))
            }
        },
    )
}
