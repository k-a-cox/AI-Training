package com.example.sudoku.ui.controls

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.sudoku.R
import com.example.sudoku.domain.state.SudokuBoardState

@Composable
fun SampleBoardPicker(
    boards: List<Pair<Int, SudokuBoardState>>,
    onBoardSelected: (Int, SudokuBoardState) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        SecondaryButton(stringResource(R.string.button_load_sample_board)) {
            expanded = true
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            boards.forEach { (name, board) ->
                DropdownMenuItem(
                    text = { Text(stringResource(name)) },
                    onClick = {
                        onBoardSelected(name, board)
                        expanded = false
                    }
                )
            }
        }
    }
}