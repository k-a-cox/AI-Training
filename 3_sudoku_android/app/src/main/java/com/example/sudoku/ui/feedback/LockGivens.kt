package com.example.sudoku.ui.feedback

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.sudoku.R
import com.example.sudoku.domain.validators.BoardValidationResult


@Composable
fun LockGivens(
    validationAnswer: BoardValidationResult = BoardValidationResult.Valid,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
) {
    when (validationAnswer) {
        BoardValidationResult.Valid -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.lockGivens_valid_title)) },
            text = { Text(stringResource(R.string.lockGivens_valid_message)) },
            confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.lockGivens_valid_confirm)) } },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(
                        stringResource(R.string.lockGivens_valid_dismiss),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        BoardValidationResult.Incomplete -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.lockGivens_incomplete_title)) },
            text = { Text(stringResource(R.string.lockGivens_incomplete_message)) },
            confirmButton = { },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.lockGivens_incomplete_dismiss)) } }
        )

        BoardValidationResult.ImpossibleState -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.lockGivens_impossible_title)) },
            text = { Text(stringResource(R.string.lockGivens_impossible_message)) },
            confirmButton = {
                TextButton(onClick = onReset) { Text(stringResource(R.string.button_reset_game)) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.lockGivens_impossible_dismiss)) } }
        )

        is BoardValidationResult.ConflictingCells -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.lockGivens_conflicts_title)) },
            text = { Text(stringResource(R.string.lockGivens_conflicts_message)) },
            confirmButton = { },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.lockGivens_conflicts_dismiss)) } }
        )
    }
}
