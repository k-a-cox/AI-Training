package com.example.sudoku.ui.feedback

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sudoku.R
import com.example.sudoku.domain.validators.BoardValidationResult
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ImpossibleStateDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun text(resourceId: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(resourceId)

    @Test
    fun lockGivensImpossibleStateCallsResetDirectly() {
        var resets = 0
        var visible by mutableStateOf(true)
        composeRule.setContent {
            if (visible) {
                LockGivens(
                    validationAnswer = BoardValidationResult.ImpossibleState,
                    onConfirm = {},
                    onDismiss = {},
                    onReset = {
                        resets++
                        visible = false
                    },
                )
            }
        }

        composeRule.onNodeWithText(text(R.string.lockGivens_impossible_message)).assertExists()
        composeRule.onNodeWithText(text(R.string.button_reset_game)).performClick()
        composeRule.onNodeWithText(text(R.string.lockGivens_impossible_message)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.reloadConfirmation_title)).assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(1, resets) }
    }

    @Test
    fun solutionImpossibleStateCallsResetDirectly() {
        var resets = 0
        var visible by mutableStateOf(true)
        composeRule.setContent {
            if (visible) {
                SolutionValidation(
                    validationAnswer = BoardValidationResult.ImpossibleState,
                    onConfirm = {},
                    onValidDismiss = {},
                    onInvalidDismiss = {},
                    onReset = {
                        resets++
                        visible = false
                    },
                )
            }
        }

        composeRule.onNodeWithText(text(R.string.solutionValidation_impossible_message)).assertExists()
        composeRule.onNodeWithText(text(R.string.button_reset_game)).performClick()
        composeRule.onNodeWithText(text(R.string.solutionValidation_impossible_message)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.reloadConfirmation_title)).assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(1, resets) }
    }
}
