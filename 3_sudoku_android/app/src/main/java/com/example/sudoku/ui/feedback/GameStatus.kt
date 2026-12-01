package com.example.sudoku.ui.feedback

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sudoku.R
import com.example.sudoku.domain.GamePhase

@Composable
fun GameStatus(gamePhase: GamePhase, loadedPuzzleNameRes: Int? = null) {
    val phase = stringResource(
        when (gamePhase) {
            GamePhase.EnteringGivens -> R.string.game_phase_entering_givens
            GamePhase.Playing -> R.string.game_phase_playing
            GamePhase.Solved -> R.string.game_phase_solved
        }
    )
    Column(
        modifier = Modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.game_phase_label, phase), style = MaterialTheme.typography.labelLarge)
        val puzzleName = stringResource(loadedPuzzleNameRes ?: R.string.starter_puzzle_manual)
        Text(stringResource(R.string.starter_puzzle_label, puzzleName), style = MaterialTheme.typography.labelLarge)
    }
}

@Preview
@Composable
fun Givens() {
    GameStatus(GamePhase.EnteringGivens)
}

@Preview
@Composable
fun Playing() {
    GameStatus(GamePhase.Playing)
}

@Preview
@Composable
fun Solved() {
    GameStatus(GamePhase.Solved)
}