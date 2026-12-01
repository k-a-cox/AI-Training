package com.example.sudoku

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private fun hasRole(role: Role): SemanticsMatcher =
    SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun text(resourceId: Int): String = composeRule.activity.getString(resourceId)

    private fun cell(index: Int): SemanticsNodeInteraction =
        composeRule.onNodeWithTag("cell_$index")

    private fun cells() = composeRule.onAllNodes(
        SemanticsMatcher("Sudoku cell") {
            it.config.contains(SemanticsProperties.TestTag) &&
                it.config[SemanticsProperties.TestTag].startsWith("cell_")
        }
    )

    private fun pressDigit(digit: Int) {
        composeRule.onNode(hasRole(Role.Button) and hasText(digit.toString())).performClick()
    }

    private fun enterGiven5AtIndex0AndStartPlaying() {
        cell(0).performClick()
        pressDigit(5)
        confirmGivens()
    }

    private fun startPlayingWithOneEmptyCell() {
        composeRule.onNodeWithText(text(R.string.button_load_sample_board)).performClick()
        composeRule.onNodeWithText(text(R.string.sample_solved_board)).performClick()
        cell(0).performClick()
        composeRule.onNodeWithText(text(R.string.button_clear_cell)).performClick()
        cell(0).performClick()
        confirmGivens()
    }

    private fun confirmGivens() {
        composeRule.onNodeWithText(text(R.string.button_lock_givens)).performClick()
        composeRule.onNodeWithText(text(R.string.lockGivens_valid_confirm)).performClick()
    }

    private fun confirmReload() {
        composeRule.onNodeWithText(text(R.string.reloadConfirmation_confirm)).performClick()
    }

    private fun selectSample(resourceId: Int) {
        composeRule.onNodeWithText(text(R.string.button_load_sample_board)).performClick()
        composeRule.onNodeWithText(text(resourceId)).performClick()
    }

    private fun addAndRemoveCandidateNotes(): SemanticsNodeInteraction {
        enterGiven5AtIndex0AndStartPlaying()

        val emptyCell = cell(1)
        emptyCell.performClick()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).performClick()
        pressDigit(5)
        pressDigit(9)
        emptyCell.assert(hasText("5"))
        emptyCell.assert(hasText("9"))

        pressDigit(5)
        emptyCell.assert(!hasText("5"))
        emptyCell.assert(hasText("9"))
        return emptyCell
    }

    @Test
    fun enteringAndErasingDigitUpdatesSelectedCell() {
        val firstCell = cell(0)

        firstCell.performClick()
        composeRule.onNodeWithText("5").performClick()
        firstCell.assert(hasText("5"))

        composeRule.onNodeWithText(text(R.string.button_clear_cell)).performClick()
        firstCell.assert(!hasText("5"))
    }

    @Test
    fun enteringValueReplacesCandidateNotes() {
        val emptyCell = addAndRemoveCandidateNotes()
        composeRule.onNodeWithText(text(R.string.button_notes_active)).performClick()
        pressDigit(4)
        emptyCell.assert(hasText("4"))
        emptyCell.assert(!hasText("9"))
    }

    @Test
    fun clearCellRemovesCandidateNotes() {
        val emptyCell = addAndRemoveCandidateNotes()
        pressDigit(5)
        emptyCell.assert(hasText("5"))
        emptyCell.assert(hasText("9"))

        composeRule.onNodeWithText(text(R.string.button_clear_cell)).performClick()
        emptyCell.assert(!hasText("5"))
        emptyCell.assert(!hasText("9"))
    }

    @Test
    fun givensCanBeEnteredAndConfirmed() {
        val givenCell = cell(0)
        givenCell.performClick()
        pressDigit(5)
        givenCell.assert(hasText("5"))

        composeRule.onNodeWithText(text(R.string.button_lock_givens)).performClick()
        composeRule.onNodeWithText(text(R.string.lockGivens_valid_message))
            .assertExists()
        composeRule.onNodeWithText(text(R.string.lockGivens_valid_confirm)).performClick()

        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).assertExists()
        composeRule.onNodeWithText(text(R.string.button_lock_givens)).assertDoesNotExist()
        givenCell.assert(hasText("5"))
    }

    @Test
    fun incompleteBoardIsReportedBeforeConflicts() {
        enterGiven5AtIndex0AndStartPlaying()

        cell(1).performClick()
        pressDigit(5)
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).performClick()

        composeRule.onNodeWithText(text(R.string.solutionValidation_incomplete_message))
            .assertExists()
        composeRule.onNodeWithText(
            text(R.string.solutionValidation_conflicts_message)
        ).assertDoesNotExist()
    }

    @Test
    fun fullBoardWithConflictsIsReported() {
        startPlayingWithOneEmptyCell()

        val emptyCell = cell(0)
        emptyCell.performClick()
        pressDigit(3)
        emptyCell.assert(hasText("3"))
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).performClick()

        composeRule.onNodeWithText(
            text(R.string.solutionValidation_conflicts_message)
        ).assertExists()
        composeRule.onNodeWithText(text(R.string.solutionValidation_conflicts_dismiss))
            .performClick()
        emptyCell.assert(hasText("3"))
    }

    @Test
    fun confirmedGivenCannotBeChangedOrErased() {
        enterGiven5AtIndex0AndStartPlaying()

        val givenCell = cell(0)
        pressDigit(4)
        givenCell.assert(hasText("5"))
        composeRule.onNodeWithText(text(R.string.button_clear_cell)).performClick()
        givenCell.assert(hasText("5"))

        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).performClick()
        pressDigit(4)
        givenCell.assert(hasText("5"))
        givenCell.assert(!hasText("4"))
        composeRule.onNodeWithText(text(R.string.button_notes_active)).performClick()

        val emptyCell = cell(1)
        emptyCell.performClick()
        pressDigit(4)
        emptyCell.assert(hasText("4"))
    }

    @Test
    fun solvedBoardCannotBeEditedAfterReview() {
        startPlayingWithOneEmptyCell()

        val solvedCell = cell(0)
        solvedCell.performClick()
        pressDigit(5)
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).performClick()
        composeRule.onNodeWithText(text(R.string.solutionValidation_valid_solution)).assertExists()
        composeRule.onNodeWithText(text(R.string.solutionValidation_valid_dismiss)).performClick()

        solvedCell.performClick()
        solvedCell.assert(hasText("5"))
        composeRule.onNode(hasRole(Role.Button) and hasText("5")).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.button_clear_cell)).assertDoesNotExist()
    }

    @Test
    fun confirmingNewGameAfterWinningResetsBoard() {
        startPlayingWithOneEmptyCell()

        cell(0).performClick()
        pressDigit(5)
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).performClick()
        composeRule.onNodeWithText(text(R.string.solutionValidation_valid_solution)).assertExists()
        composeRule.onNodeWithText(text(R.string.solutionValidation_valid_confirm)).performClick()

        val cells = cells()
        cells.assertCountEquals(81)
        cells.assertAll(!SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
        composeRule.onNodeWithText(text(R.string.button_lock_givens)).assertExists()
    }

    @Test
    fun emptyGivensAreRejectedAndCanBeEntered() {
        composeRule.onNodeWithText(text(R.string.button_lock_givens)).performClick()
        composeRule.onNodeWithText(text(R.string.lockGivens_incomplete_message)).assertExists()
        composeRule.onNodeWithText(text(R.string.lockGivens_valid_confirm)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.lockGivens_incomplete_dismiss)).performClick()

        cell(0).performClick()
        pressDigit(5)
        confirmGivens()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).assertExists()
    }

    @Test
    fun conflictingGivensAreRejectedAndCanBeCorrected() {
        val firstCell = cell(0)
        val secondCell = cell(1)
        firstCell.performClick()
        pressDigit(5)
        secondCell.performClick()
        pressDigit(5)

        composeRule.onNodeWithText(text(R.string.button_lock_givens)).performClick()
        composeRule.onNodeWithText(text(R.string.lockGivens_conflicts_message))
            .assertExists()
        composeRule.onNodeWithText(text(R.string.lockGivens_valid_confirm)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.lockGivens_conflicts_dismiss)).performClick()

        pressDigit(4)
        secondCell.assert(hasText("4"))
        confirmGivens()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).assertExists()
    }

    @Test
    fun cancellingGivensConfirmationAllowsFurtherEditing() {
        val firstCell = cell(0)
        firstCell.performClick()
        pressDigit(5)
        composeRule.onNodeWithText(text(R.string.button_lock_givens)).performClick()
        composeRule.onNodeWithText(text(R.string.lockGivens_valid_message)).assertExists()
        composeRule.onNodeWithText(text(R.string.lockGivens_valid_dismiss)).performClick()

        pressDigit(4)
        firstCell.assert(hasText("4"))
        confirmGivens()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).assertExists()
    }

    @Test
    fun resettingDuringPlayClearsBoardAndReturnsToGivensEntry() {
        enterGiven5AtIndex0AndStartPlaying()
        cell(1).performClick()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).performClick()
        pressDigit(4)
        composeRule.onNodeWithText(text(R.string.button_reset_game)).performClick()
        confirmReload()

        composeRule.onNodeWithText(text(R.string.button_lock_givens)).assertExists()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive))
            .assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.button_notes_active))
            .assertDoesNotExist()
        pressDigit(3)
        val cells = cells()
        cells.assertCountEquals(81)
        cells.assertAll(!SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
        cell(0).performClick()
        pressDigit(3)
        cell(0).assert(hasText("3"))
    }

    @Test
    fun resetOnBlankBoardDoesNotRequireConfirmation() {
        cell(0).performClick()
        composeRule.onNodeWithText(text(R.string.button_reset_game)).performClick()

        composeRule.onNodeWithText(text(R.string.reloadConfirmation_title)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.button_lock_givens)).assertExists()
        pressDigit(5)
        cell(0).assert(!hasText("5"))
    }

    @Test
    fun cancellingResetPreservesGameAndNotes() {
        enterGiven5AtIndex0AndStartPlaying()
        cell(1).performClick()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).performClick()
        pressDigit(4)

        composeRule.onNodeWithText(text(R.string.button_reset_game)).performClick()
        composeRule.onNodeWithText(text(R.string.reloadConfirmation_dismiss)).performClick()

        cell(0).assert(hasText("5"))
        cell(1).assert(hasText("4"))
        composeRule.onNodeWithText(text(R.string.button_notes_active)).assertExists()
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).assertExists()
    }

    @Test
    fun cancellingSampleReplacementPreservesGameAndNotes() {
        enterGiven5AtIndex0AndStartPlaying()
        cell(1).performClick()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).performClick()
        pressDigit(4)

        selectSample(R.string.sample_unique_easy)
        composeRule.onNodeWithText(text(R.string.reloadConfirmation_dismiss)).performClick()

        cell(0).assert(hasText("5"))
        cell(1).assert(hasText("4"))
        composeRule.onNodeWithText(text(R.string.button_notes_active)).assertExists()
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).assertExists()
    }

    @Test
    fun confirmingSampleReplacementLoadsSelectedBoardAndResetsPlay() {
        enterGiven5AtIndex0AndStartPlaying()
        cell(1).performClick()
        composeRule.onNodeWithText(text(R.string.button_notes_inactive)).performClick()
        pressDigit(4)

        selectSample(R.string.sample_unique_easy)
        composeRule.onNodeWithText(text(R.string.reloadConfirmation_message)).assertExists()
        confirmReload()

        cell(0).assert(hasText("1"))
        cell(1).assert(hasText("2"))
        composeRule.onNodeWithText(text(R.string.button_lock_givens)).assertExists()
        composeRule.onNodeWithText(text(R.string.button_notes_active)).assertDoesNotExist()
        composeRule.onNodeWithText(
            composeRule.activity.getString(
                R.string.starter_puzzle_label,
                text(R.string.sample_unique_easy),
            )
        ).assertExists()
    }

    @Test
    fun sampleOnBlankBoardLoadsWithoutConfirmation() {
        selectSample(R.string.sample_unique_easy)

        composeRule.onNodeWithText(text(R.string.reloadConfirmation_title)).assertDoesNotExist()
        cell(0).assert(hasText("1"))
    }

    @Test
    fun correctingConflictAllowsSuccessfulValidation() {
        startPlayingWithOneEmptyCell()
        val cell = cell(0)
        cell.performClick()
        pressDigit(3)
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).performClick()
        composeRule.onNodeWithText(text(R.string.solutionValidation_conflicts_message))
            .assertExists()
        composeRule.onNodeWithText(text(R.string.solutionValidation_conflicts_dismiss))
            .performClick()

        pressDigit(5)
        cell.assert(hasText("5"))
        composeRule.onNodeWithText(text(R.string.button_validate_solution)).performClick()
        composeRule.onNodeWithText(text(R.string.solutionValidation_valid_solution)).assertExists()
    }

}
