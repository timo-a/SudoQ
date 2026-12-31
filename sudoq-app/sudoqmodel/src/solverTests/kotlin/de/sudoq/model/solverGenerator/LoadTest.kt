package de.sudoq.model.solverGenerator

import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import de.sudoq.model.testutils.sudokuloading.api.SudokuLoadingService
import org.amshove.kluent.`should not be null`
import org.junit.jupiter.api.Test
import java.nio.file.Path

class LoadTest {

    private val sudokuLoadingService = SudokuLoadingService()
    private val solverSudokuLoadingService = SolverSudokuLoadingService()

    @Test
    fun loadStandard9x9() {
        val sudoku = sudokuLoadingService.readSudoku(
            Path.of("sudokus/standard9x9/9_lockedCandidates_1.pretty"),
            Complexity.arbitrary
        )

        sudoku.`should not be null`()
    }

    @Test
    fun loadSamurai() {
        val sudoku = solverSudokuLoadingService.readSolverSudoku(
            Path.of("sudokus/samurai/samurai_regression2_1.pretty"),
            Complexity.arbitrary
        )

        sudoku.`should not be null`()
    }
}
