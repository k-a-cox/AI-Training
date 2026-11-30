package com.example.sudoku.domain.validators

sealed class BoardValidationResult {
    object Valid : BoardValidationResult()
    object Incomplete : BoardValidationResult()
    object ImpossibleState : BoardValidationResult()
    data class ConflictingCells(val cellIndexes: Set<Int>) : BoardValidationResult()
}
