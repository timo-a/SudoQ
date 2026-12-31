package de.sudoq.model.solverGenerator.FastSolver

import de.sudoq.model.solverGenerator.FastSolver.DLX2.SamuraiSolver
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import org.amshove.kluent.`should be true`
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.nio.file.Path

class SamuraiRegressionTest {

    private val solverSudokuLoadingService = SolverSudokuLoadingService()

    @Test
    fun samurai1() {
        val s = solverSudokuLoadingService.readSolverSudoku(
            Path.of("sudokus/samurai/samurai_regression2_1.pretty"),
            Complexity.arbitrary
        )
        val fs = SamuraiSolver(s)
        fs.isAmbiguous.`should be true`()
    }

    @Test
    fun samurai2() {
        val s = solverSudokuLoadingService.readSolverSudoku(
            Path.of("sudokus/samurai/samurai_regression2_2.pretty"),
            Complexity.arbitrary
        )
        val fs = SamuraiSolver(s)
        fs.isAmbiguous.`should be true`()
    }

    @Test
    fun samurai2fromFile() {
        val s = solverSudokuLoadingService.readSolverSudoku(
            Path.of("sudokus/samurai/samurai_empty_1.pretty"),
            Complexity.arbitrary
        )
        val fs = SamuraiSolver(s)
        fs.isAmbiguous.`should be true`()
    }

    @ParameterizedTest
    @ValueSource(ints = [0,1,2,3,4,5,6,7,8])
    fun permutation(i: Int) {
        val s = solverSudokuLoadingService.readSolverSudoku(
            Path.of("sudokus/samurai/samurai_badpattern_$i.pretty"),
            Complexity.arbitrary
        )
        val fs = SamuraiSolver(s)
        fs.isAmbiguous.`should be true`()
    }

}
