package com.example.sudoku.app

import com.example.sudoku.domain.InputMode
import com.example.sudoku.domain.state.SudokuBoardState
import com.example.sudoku.ui.controls.ControlAction

fun GameState.reduce(action: ControlAction): GameState = when (action) {
    is ControlAction.Digit -> clearHighlights().copy(
        board = board.setValue(
            action.value,
            inputMode = if (notesOn) InputMode.Notes else InputMode.Value
        )
    )

    ControlAction.Erase -> clearHighlights().copy(board = board.clearValue())
    ControlAction.ToggleNotes -> copy(notesOn = !notesOn)
    is ControlAction.PickBoard -> requestReload(action.value, action.nameRes)

    ControlAction.Restart -> requestReload(SudokuBoardState())
    ControlAction.NewGame -> newGame()
    ControlAction.LockGivens -> copy(showLockGivensDialog = true)
    ControlAction.SubmitBoard -> copy(showSubmitBoardDialog = true)
}
