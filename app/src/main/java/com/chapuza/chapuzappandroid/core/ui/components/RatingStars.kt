package com.chapuza.chapuzappandroid.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme
import androidx.compose.ui.res.stringResource
import com.chapuza.chapuzappandroid.R
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.roundToInt

@Composable
fun RatingStars(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: Dp = 16.dp,
    onRatingChange: ((Int) -> Unit)? = null,
    enabled: Boolean = true,
) {
    val description = stringResource(R.string.review_score, rating.roundToInt())
    Row(
        modifier = if (onRatingChange == null) modifier.semantics { contentDescription = description }
        else modifier.selectableGroup(),
    ) {
        repeat(5) { index ->
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = if (onRatingChange != null) stringResource(R.string.review_score, index + 1) else null,
                tint = if (index < rating.roundToInt()) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                modifier = if (onRatingChange == null) Modifier.size(starSize) else Modifier
                    .weight(1f, fill = false)
                    .size(48.dp)
                    .selectable(
                        selected = rating.roundToInt() == index + 1,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onRatingChange(index + 1) },
                    )
                    .padding(8.dp),
            )
        }

    }
}

@Preview(showBackground = true)
@Composable
private fun RatingStarsPreview() {
    ChapuZappAndroidTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RatingStars(rating = 4.3f)
            RatingStars(rating = 2f, starSize = 24.dp)
        }
    }
}
