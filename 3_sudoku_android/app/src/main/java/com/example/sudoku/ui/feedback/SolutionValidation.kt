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
fun SolutionValidation(
    validationAnswer: BoardValidationResult,
    onConfirm: () -> Unit,
    onValidDismiss: () -> Unit,
    onInvalidDismiss: () -> Unit,
    onReset: () -> Unit,
) {
    when (validationAnswer) {
        BoardValidationResult.Valid -> AlertDialog(
            onDismissRequest = onValidDismiss,
            title = { Text(stringResource(R.string.solutionValidation_valid_title)) },
            text = { Text(stringResource(R.string.solutionValidation_valid_solution)) },
            confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.solutionValidation_valid_confirm)) } },
            dismissButton = {
                TextButton(onClick = onValidDismiss) {
                    Text(
                        stringResource(R.string.solutionValidation_valid_dismiss),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            })

        BoardValidationResult.Incomplete -> AlertDialog(
            onDismissRequest = onInvalidDismiss,
            title = { Text(stringResource(R.string.solutionValidation_incomplete_title)) },
            text = { Text(stringResource(R.string.solutionValidation_incomplete_message)) },
            confirmButton = { },
            dismissButton = { TextButton(onClick = onInvalidDismiss) { Text(stringResource(R.string.solutionValidation_incomplete_dismiss)) } })

        is BoardValidationResult.ConflictingCells -> AlertDialog(
            onDismissRequest = onInvalidDismiss,
            title = { Text(stringResource(R.string.solutionValidation_conflicts_title)) },
            text = { Text(stringResource(R.string.solutionValidation_conflicts_message)) },
            confirmButton = { },
            dismissButton = { TextButton(onClick = onInvalidDismiss) { Text(stringResource(R.string.solutionValidation_conflicts_dismiss)) } })

        BoardValidationResult.ImpossibleState -> AlertDialog(
            onDismissRequest = onInvalidDismiss,
            title = { Text(stringResource(R.string.solutionValidation_impossible_title)) },
            text = { Text(stringResource(R.string.solutionValidation_impossible_message)) },
            confirmButton = {
                TextButton(onClick = onReset) { Text(stringResource(R.string.button_reset_game)) }
            },
            dismissButton = { TextButton(onClick = onInvalidDismiss) { Text(stringResource(R.string.solutionValidation_impossible_dismiss)) } })
    }
}
