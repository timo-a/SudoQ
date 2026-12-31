package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.solverGenerator.solution.Solution
import de.sudoq.model.solverGenerator.solution.SolveDerivation
import de.sudoq.model.sudoku.Cell
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import org.amshove.kluent.`should be`
import org.amshove.kluent.`should not be`
import org.amshove.kluent.`should not be equal to`
import org.amshove.kluent.shouldContainNone
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.nio.file.Paths
import java.util.concurrent.TimeUnit

internal class SolverTests {

    private val sudokuLoadingService: SolverSudokuLoadingService = SolverSudokuLoadingService()

    @Nested
    inner class Type9X9 {

        /**
         *  Verifies that sparse sudoku can be solved
         */
        @Test
        fun test1() {
            val pattern = """
                1 2 3 | 4 5 6 | 7 8 .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
            """.trimIndent()
            val initialSudoku = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.standard9x9)
            initialSudoku.resetCandidates()
            val solver = Solver(initialSudoku, Complexity.arbitrary)
            solver.solveAll(true, false, true)
            val ls: List<Solution> = solver.solutions!!
            println(ls.first())
        }

        /** convenience init sudoku	  */
        private fun initSudoku9x9(): SolverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/9_solver_1.pretty"),
            Complexity.arbitrary
        )

        @Test
        @Timeout(value = 3, unit = TimeUnit.SECONDS)
        fun solveOneAutomaticallyApplied() {
            val solverSudoku = initSudoku9x9()
            val solver = Solver(solverSudoku, Complexity.arbitrary)
            var solution = solver.solveOne(true)
            while (solution != null && solution.action != null) {
                println("loop in test")
                val sd: SolveDerivation = solution.getDerivations().last()
                val c = solverSudoku.getCell(sd.cellIterator.next().position)
                c.currentValue `should not be equal to` Cell.EMPTYVAL
                solution = solver.solveOne(true)
            }

            // after solving everything, every cell should be filled
            solverSudoku.shouldContainNone { f -> f.currentValue == Cell.EMPTYVAL }
        }


        @Test
        @Timeout(value = 3, unit = TimeUnit.SECONDS)
        fun solveOneManuallyApplied() {
            val solverSudoku = initSudoku9x9()
            val solver = Solver(solverSudoku, Complexity.arbitrary)
            var solution = solver.solveOne(false)
            while (solution != null && solution.action != null) {
                val sd: SolveDerivation = solution.getDerivations().last()
                solution.action!!.execute()
                val c = solverSudoku.getCell(sd.cellIterator.next().position)
                c.currentValue `should not be equal to` Cell.EMPTYVAL
                solution = solver.solveOne(false)
            }

            solverSudoku.shouldContainNone { f -> f.currentValue == Cell.EMPTYVAL }
        }
        /**
         * Unique behaviour constraint is expected to fail because of 2 zeroes in the first row
         */
        @Test
        @Timeout(value = 3, unit = TimeUnit.SECONDS)
        fun solveOneIncorrect() {
            // GIVEN
            val pattern = """
                1 1 3 | 4 5 6 | 7 8 .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
            """.trimIndent()
            val initialSudoku = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.standard9x9)
            val solver = Solver(initialSudoku, Complexity.arbitrary)

            // WHEN
            val solution = solver.solveOne(true)

            // THEN
            solution `should be` null
        }

        @Test
        @Timeout(value = 3, unit = TimeUnit.SECONDS)
        fun solveAll() {
            val solverSudoku = initSudoku9x9()
            val solver = Solver(solverSudoku, Complexity.arbitrary)

            solver.solveAll(true, false, false)
            val solutions: List<Solution> = solver.solutions!!
            for (solution in solutions) {
                for (sd in solution.getDerivations()) sd `should not be` null
            }

            for (f in solverSudoku) f.currentValue `should not be equal to` Cell.EMPTYVAL
        }

        @Test
        @Timeout(value = 3, unit = TimeUnit.SECONDS)
        fun solveAllIncorrect() {
            // GIVEN
            val pattern = """
                1 1 3 | 4 5 6 | 7 8 .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
            """.trimIndent()
            val initialSudoku = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.standard9x9)
            val solver = Solver(initialSudoku, Complexity.arbitrary)

            // WHEN
            val response = solver.solveAll(true, false)

            // THEN
            response `should be` false
        }

        @Test
        fun noConstraintSaturation() {
            val pattern = """
                1 1 . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
                ------+-------+------
                . . . | . . . | . . .
                . . . | . . . | . . .
                . . . | . . . | . . .
            """.trimIndent()
            val solverSudoku = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.standard9x9)

            val solver = Solver(solverSudoku, Complexity.arbitrary)
            Assertions.assertEquals(ComplexityRelation.INVALID, solver.validateDeprecated().first)
        }

    }

    @Nested
    inner class Type16X16 {

        @Test
        fun hashing() {
            val map: MutableMap<Position?, Int?> = HashMap()
            for (i in 0..15) {
                for (j in 0..15) {
                    map[Position[i, j]] = 16 * i + j
                }
            }

            var count = 0
            for (i in 0..15) {
                for (j in 0..15) {
                    Assertions.assertEquals(map[Position[i, j]], count)
                    count++
                }
            }
        }

        @Test
        fun standard16x16() {
            val solverSudoku = sudokuLoadingService.readSolverSudoku(
                Paths.get("persistence/solversudoku/16_solver_1.pretty"),
                Complexity.arbitrary
            )

            val solver = Solver(solverSudoku, Complexity.arbitrary)
            val cr = solver.validateDeprecated()

            //assertEquals(ComplexityRelation.CONSTRAINT_SATURATION, cr); todo fix complexity determiation

        }

        @Test
        fun standard16x16No2() {
            val solverSudoku = sudokuLoadingService.readSolverSudoku(
                Paths.get("persistence/solversudoku/16_solver_2.pretty"),
                Complexity.arbitrary
            )

            val solver = Solver(solverSudoku, Complexity.arbitrary)
            val cr = solver.validateDeprecated()

            //assertEquals(ComplexityRelation.CONSTRAINT_SATURATION, cr);

        }
    }
}
