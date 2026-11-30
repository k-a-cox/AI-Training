package com.example.sudoku.app

import com.example.sudoku.domain.GamePhase
import com.example.sudoku.domain.state.SudokuBoardState
import com.example.sudoku.domain.validators.BoardValidationResult
import com.example.sudoku.domain.validators.GivensValidator

data class GameState(
    val board: SudokuBoardState = SudokuBoardState(),
    val boardPhase: GamePhase = GamePhase.EnteringGivens,
    val notesOn: Boolean = false,
    val cellsToHighlight: Set<Int> = emptySet(),
    val showLockGivensDialog: Boolean = false,
    val showSubmitBoardDialog: Boolean = false,
    val pendingReloadBoard: SudokuBoardState? = null,
    val pendingReloadNameRes: Int? = null,
    val loadedPuzzleNameRes: Int? = null,
) {

    fun clearHighlights(): GameState = copy(
        cellsToHighlight = emptySet(),
    )

    fun clearPopupFlags(): GameState = copy(
        showLockGivensDialog = false,
        showSubmitBoardDialog = false,
        pendingReloadBoard = null,
        pendingReloadNameRes = null,
    )

    fun addHighlights(validationAnswer: BoardValidationResult?): GameState = copy(
        cellsToHighlight = (validationAnswer as? BoardValidationResult.ConflictingCells)
            ?.cellIndexes ?: emptySet(),
    )

    fun lockInGivens(): GameState = clearHighlights().copy(
        board = GivensValidator.lockInGivens(board),
        boardPhase = GamePhase.Playing,
        showLockGivensDialog = false,
    )

    fun lockBoard(): GameState = clearHighlights().copy(
        boardPhase = GamePhase.Solved,
        showSubmitBoardDialog = false,
    )

    fun requestReload(newBoard: SudokuBoardState, nameRes: Int? = null): GameState =
        if (board.cells.all { it.value == null && it.notes.isEmpty() }) {
            loadBoard(newBoard, nameRes)
        } else {
            copy(
                pendingReloadBoard = newBoard,
                pendingReloadNameRes = nameRes,
            )
        }

    fun confirmReload(): GameState {
        val newBoard = requireNotNull(pendingReloadBoard) {
            "Cannot confirm a reload when no replacement board is pending."
        }
        return loadBoard(newBoard, pendingReloadNameRes)
    }

    private fun loadBoard(newBoard: SudokuBoardState, nameRes: Int?): GameState =
        newGame().copy(
            board = newBoard,
            loadedPuzzleNameRes = nameRes,
        )

    fun newGame(): GameState = clearHighlights().clearPopupFlags().copy(
        board = SudokuBoardState(),
        boardPhase = GamePhase.EnteringGivens,
        notesOn = false,
        loadedPuzzleNameRes = null,
    )
}
