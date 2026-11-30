package com.example.sudoku.ui.controls

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sudoku.R
import com.example.sudoku.domain.GamePhase
import com.example.sudoku.domain.samples.PuzzleSampleBoards


@Composable
fun ControlBoard(
    gamePhase: GamePhase,
    showNotes: Boolean,
    onAction: (ControlAction) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        when (gamePhase) {
            GamePhase.EnteringGivens -> {
                DigitPad(onAction)
                ButtonRow {
                    SecondaryButton(stringResource(R.string.button_clear_cell)) {
                        onAction(ControlAction.Erase)
                    }
                    PrimaryButton(
                        stringResource(R.string.button_lock_givens),
                        ControlAction.LockGivens,
                        onAction
                    )
                }
            }

            GamePhase.Playing -> {
                DigitPad(onAction)
                ButtonRow {
                    SecondaryButton(stringResource(R.string.button_clear_cell)) {
                        onAction(ControlAction.Erase)
                    }
                    Surface(
                        checked = showNotes,
                        onCheckedChange = { onAction(ControlAction.ToggleNotes) },
                        shape = ButtonDefaults.shape,
                        color = if (showNotes) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surface,
                        contentColor = if (showNotes) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    ) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .padding(ButtonDefaults.ContentPadding),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                stringResource(
                                    if (showNotes) R.string.button_notes_active
                                    else R.string.button_notes_inactive
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
                ButtonRow {
                    PrimaryButton(
                        stringResource(R.string.button_validate_solution),
                        ControlAction.SubmitBoard,
                        onAction
                    )
                }
            }

            GamePhase.Solved -> {
                ButtonRow {
                    PrimaryButton(
                        stringResource(R.string.button_new_game),
                        ControlAction.NewGame,
                        onAction
                    )
                }
            }
        }
    }
}

@Composable
fun PuzzleControls(onAction: (ControlAction) -> Unit) {
    Row(
        modifier = Modifier.padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SecondaryButton(stringResource(R.string.button_reset_game)) {
            onAction(ControlAction.Restart)
        }
        SampleBoardPicker(
            boards = PuzzleSampleBoards.all,
            onBoardSelected = { name, board -> onAction(ControlAction.PickBoard(board, name)) },
        )
    }
}

@Composable
private fun DigitPad(onAction: (ControlAction) -> Unit) {
    NumberPad(
        onDigitClick = { digit -> onAction(ControlAction.Digit(digit)) },
        modifier = Modifier.fillMaxWidth(0.5f),
    )
}

@Composable
private fun ButtonRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}


@Composable
internal fun PrimaryButton(
    message: String,
    action: ControlAction,
    onAction: (ControlAction) -> Unit,
) {
    Button(onClick = { onAction(action) }) {
        Text(message)
    }
}

@Composable
internal fun SecondaryButton(message: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Text(message)
    }
}

@Composable
private fun ShowUI(gamePhase: GamePhase, showNotes: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PuzzleControls(onAction = {})
        ControlBoard(
            gamePhase = gamePhase, showNotes = showNotes, onAction = {})
    }
}

@Preview
@Composable
fun Givens() {
    ShowUI(gamePhase = GamePhase.EnteringGivens)
}

@Preview
@Composable
fun Playing() {
    ShowUI(gamePhase = GamePhase.Playing)
}

@Preview
@Composable
fun PlayingNotes() {
    ShowUI(gamePhase = GamePhase.Playing, showNotes = true)
}

@Preview
@Composable
fun Solved() {
    ShowUI(gamePhase = GamePhase.Solved)
}