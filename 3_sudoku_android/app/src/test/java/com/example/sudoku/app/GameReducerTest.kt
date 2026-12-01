package com.example.sudoku.app

import com.example.sudoku.domain.GamePhase
import com.example.sudoku.domain.InputMode
import com.example.sudoku.domain.samples.PuzzleSampleBoards
import com.example.sudoku.domain.state.SudokuBoardState
import com.example.sudoku.domain.validators.BoardValidationResult
import com.example.sudoku.ui.controls.ControlAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GameReducerTest {

    @Test
    fun digit_setsValueInSelectedCell() {
        val selectedIndex = 5
        val state = GameState(board = SudokuBoardState(selectedCell = selectedIndex))

        val updated = state.reduce(ControlAction.Digit(7))

        assertEquals(7, updated.board.cells[selectedIndex].value)
    }

    @Test
    fun digit_withNotesOn_togglesNoteInsteadOfSettingValue() {
        val selectedIndex = 5
        val state = GameState(board = SudokuBoardState(selectedCell = selectedIndex))
            .reduce(ControlAction.ToggleNotes)

        val withNote = state.reduce(ControlAction.Digit(7))
        val withoutNote = withNote.reduce(ControlAction.Digit(7))

        assertEquals(null, withNote.board.cells[selectedIndex].value)
        assertEquals(setOf(7), withNote.board.cells[selectedIndex].notes)
        assertEquals(emptySet<Int>(), withoutNote.board.cells[selectedIndex].notes)
    }

    @Test
    fun digit_afterTurningNotesOff_setsValueAndClearsNotes() {
        val selectedIndex = 5
        val state = GameState(board = SudokuBoardState(selectedCell = selectedIndex))
            .reduce(ControlAction.ToggleNotes)
            .reduce(ControlAction.Digit(7))
            .reduce(ControlAction.ToggleNotes)

        val updated = state.reduce(ControlAction.Digit(3))

        assertEquals(3, updated.board.cells[selectedIndex].value)
        assertEquals(emptySet<Int>(), updated.board.cells[selectedIndex].notes)
    }

    @Test
    fun digit_withNoSelectedCell_leavesBoardUnchanged() {
        val selectedIndex = null
        val state = GameState(board = SudokuBoardState(selectedCell = selectedIndex))

        val updated = state.reduce(ControlAction.Digit(7))

        assertEquals(state, updated)
    }

    @Test
    fun erase_clearsSelectedCellValue() {
        val selectedIndex = 5
        val state = GameState(board = SudokuBoardState(selectedCell = selectedIndex).setValue(7))

        val updated = state.reduce(ControlAction.Erase)

        assertEquals(null, updated.board.cells[selectedIndex].value)
    }

    @Test
    fun erase_withNotesOn_clearsSelectedCellNotes() {
        val selectedIndex = 5
        val state = GameState(board = SudokuBoardState(selectedCell = selectedIndex))
            .reduce(ControlAction.ToggleNotes)
            .reduce(ControlAction.Digit(7))

        val updated = state.reduce(ControlAction.Erase)

        assertEquals(emptySet<Int>(), updated.board.cells[selectedIndex].notes)
    }

    @Test
    fun toggleNotes_flipsNotesOn() {
        val state = GameState()
        val updated = state.reduce(ControlAction.ToggleNotes)

        assertEquals(true, updated.notesOn)
    }

    @Test
    fun toggleNotes_twice_returnsToOriginalState() {
        val state = GameState()
        val updated = state.reduce(ControlAction.ToggleNotes).reduce(ControlAction.ToggleNotes)

        assertEquals(false, updated.notesOn)
    }

    @Test
    fun pickBoard_queuesReplacementWithoutChangingGame() {
        val selectedIndex = 5
        val state = GameState(
            board = SudokuBoardState(selectedCell = selectedIndex).setValue(7),
            boardPhase = GamePhase.Playing,
            notesOn = true,
        )
        val nameRes = 123
        val updated = state.reduce(ControlAction.PickBoard(PuzzleSampleBoards.uniqueEasyBoard, nameRes))

        assertEquals(
            state.copy(
                pendingReloadBoard = PuzzleSampleBoards.uniqueEasyBoard,
                pendingReloadNameRes = nameRes,
            ),
            updated,
        )
    }

    @Test
    fun pickBoard_onEmptyBoard_loadsImmediately() {
        val state = GameState(board = SudokuBoardState(selectedCell = 5))
        val updated = state.reduce(ControlAction.PickBoard(PuzzleSampleBoards.uniqueEasyBoard, 123))

        assertEquals(
            GameState(board = PuzzleSampleBoards.uniqueEasyBoard, loadedPuzzleNameRes = 123),
            updated,
        )
    }

    @Test
    fun restart_queuesEmptyBoardWithoutChangingGame() {
        val state = GameState(
            board = PuzzleSampleBoards.uniqueEasyBoard,
            boardPhase = GamePhase.Playing,
            notesOn = true,
        )
        val updated = state.reduce(ControlAction.Restart)

        assertEquals(state.copy(pendingReloadBoard = SudokuBoardState()), updated)
    }

    @Test
    fun restart_onEmptyBoard_resetsImmediately() {
        val state = GameState(board = SudokuBoardState(selectedCell = 5))
        val updated = state.reduce(ControlAction.Restart)

        assertEquals(GameState(), updated)
    }

    @Test
    fun reload_onBoardWithOnlyNotes_queuesReplacement() {
        val board = SudokuBoardState(selectedCell = 5).setValue(7, InputMode.Notes)
        val state = GameState(board = board)

        assertEquals(
            state.copy(pendingReloadBoard = SudokuBoardState()),
            state.reduce(ControlAction.Restart),
        )
        assertEquals(
            state.copy(
                pendingReloadBoard = PuzzleSampleBoards.uniqueEasyBoard,
                pendingReloadNameRes = 123,
            ),
            state.reduce(ControlAction.PickBoard(PuzzleSampleBoards.uniqueEasyBoard, 123)),
        )
    }

    @Test
    fun confirmPickBoard_loadsSampleAndResetsGameState() {
        val state = GameState(
            board = SudokuBoardState(selectedCell = 5).setValue(7),
            boardPhase = GamePhase.Playing,
            notesOn = true,
            cellsToHighlight = setOf(5),
            showLockGivensDialog = true,
            showSubmitBoardDialog = true,
            loadedPuzzleNameRes = 456,
        )
        val pending = state.reduce(ControlAction.PickBoard(PuzzleSampleBoards.uniqueEasyBoard, 123))

        val updated = pending.confirmReload()

        assertEquals(
            GameState(board = PuzzleSampleBoards.uniqueEasyBoard, loadedPuzzleNameRes = 123),
            updated,
        )
    }

    @Test
    fun confirmRestart_returnsEmptyGame() {
        val state = GameState(
            board = PuzzleSampleBoards.uniqueEasyBoard,
            boardPhase = GamePhase.Solved,
            notesOn = true,
            cellsToHighlight = setOf(5),
            loadedPuzzleNameRes = 123,
        )

        val updated = state.reduce(ControlAction.Restart).confirmReload()

        assertEquals(GameState(), updated)
    }

    @Test
    fun cancelReload_clearsPendingReplacementWithoutChangingGame() {
        val state = GameState(
            board = SudokuBoardState(selectedCell = 5).setValue(7),
            boardPhase = GamePhase.Playing,
            notesOn = true,
            cellsToHighlight = setOf(5),
            loadedPuzzleNameRes = 456,
        )
        val pending = state.reduce(ControlAction.PickBoard(PuzzleSampleBoards.uniqueEasyBoard, 123))

        val updated = pending.clearPopupFlags()

        assertEquals(state, updated)
    }

    @Test
    fun clearPopupFlags_clearsDialogsAndPendingReplacement() {
        val state = GameState(
            showLockGivensDialog = true,
            showSubmitBoardDialog = true,
            pendingReloadBoard = PuzzleSampleBoards.uniqueEasyBoard,
            pendingReloadNameRes = 123,
            cellsToHighlight = setOf(5),
        )

        val updated = state.clearPopupFlags()

        assertEquals(GameState(cellsToHighlight = setOf(5)), updated)
    }

    @Test
    fun confirmReload_withoutPendingBoard_throws() {
        assertThrows(IllegalArgumentException::class.java) {
            GameState().confirmReload()
        }
    }

    @Test
    fun addHighlights_usesConflictIndexes() {
        val state = GameState(cellsToHighlight = setOf(9))

        val updated = state.addHighlights(BoardValidationResult.ConflictingCells(setOf(1, 2)))

        assertEquals(setOf(1, 2), updated.cellsToHighlight)
    }

    @Test
    fun addHighlights_withoutConflicts_clearsHighlights() {
        val state = GameState(cellsToHighlight = setOf(9))
        val results = listOf(
            BoardValidationResult.Valid,
            BoardValidationResult.Incomplete,
            BoardValidationResult.ImpossibleState,
            null,
        )

        results.forEach { result ->
            assertEquals(emptySet<Int>(), state.addHighlights(result).cellsToHighlight)
        }
    }

    @Test
    fun newGame_clearsBoardAndPopupStateImmediately() {
        val state = GameState(
            board = PuzzleSampleBoards.uniqueEasyBoard,
            boardPhase = GamePhase.Playing,
            notesOn = true,
            cellsToHighlight = setOf(5),
            showLockGivensDialog = true,
            showSubmitBoardDialog = true,
            pendingReloadBoard = PuzzleSampleBoards.solvedBoard,
            pendingReloadNameRes = 123,
            loadedPuzzleNameRes = 456,
        )

        assertEquals(GameState(), state.newGame())
    }

    @Test
    fun lockInGivens_locksValuesAndMovesToPlayingPhase() {
        val selectedIndex = 5
        val state = GameState(
            board = SudokuBoardState(selectedCell = selectedIndex).setValue(7),
            showLockGivensDialog = true
        )

        val updated = state.lockInGivens()

        assertEquals(GamePhase.Playing, updated.boardPhase)
        assertEquals(true, updated.board.cells[selectedIndex].isGiven)
        assertEquals(false, updated.board.cells[0].isGiven)
        assertEquals(7, updated.board.cells[selectedIndex].value)
        assertEquals(selectedIndex, updated.board.selectedCell)
        assertEquals(false, updated.showLockGivensDialog)
    }

    @Test
    fun lockGivens_showsLockGivensDialog() {
        val state = GameState(board = PuzzleSampleBoards.uniqueEasyBoard)
        val updated = state.reduce(ControlAction.LockGivens)

        assertEquals(true, updated.showLockGivensDialog)
    }

    @Test
    fun lockGivens_doesNotChangeBoard() {
        val state = GameState(board = PuzzleSampleBoards.uniqueEasyBoard)
        val updated = state.reduce(ControlAction.LockGivens)

        assertEquals(state.board, updated.board)
    }
}
