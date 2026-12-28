package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.solverGenerator.solution.Solution
import de.sudoq.model.solverGenerator.solution.SolveDerivation
import de.sudoq.model.sudoku.Cell
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests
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
    private val sudokuTypeRepo: SudokuTypeRepo4Tests = SudokuTypeRepo4Tests()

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

        private fun emptySudoku9x9(): SolverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/9_empty_1.pretty"),
            Complexity.arbitrary
        )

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

// TEMPLATE 16x16
        /*
 * sudoku16x16.getField(Position.get(0, 0)).setCurrentValue(0); sudoku16x16.getField(Position.get(1,
 * 0)).setCurrentValue(6); sudoku16x16.getField(Position.get(2, 0)).setCurrentValue(7); sudoku16x16.getField(new
 * Position(3, 0)).setCurrentValue(1); sudoku16x16.getField(Position.get(4, 0)).setCurrentValue(5);
 * sudoku16x16.getField(Position.get(5, 0)).setCurrentValue(12); sudoku16x16.getField(Position.get(6,
 * 0)).setCurrentValue(3); sudoku16x16.getField(Position.get(7, 0)).setCurrentValue(13); sudoku16x16.getField(new
 * Position(8, 0)).setCurrentValue(10); sudoku16x16.getField(Position.get(9, 0)).setCurrentValue(15);
 * sudoku16x16.getField(Position.get(10, 0)).setCurrentValue(8); sudoku16x16.getField(Position.get(11,
 * 0)).setCurrentValue(14); sudoku16x16.getField(Position.get(12, 0)).setCurrentValue(11); sudoku16x16.getField(new
 * Position(13, 0)).setCurrentValue(2); sudoku16x16.getField(Position.get(14, 0)).setCurrentValue(9);
 * sudoku16x16.getField(Position.get(15, 0)).setCurrentValue(4); sudoku16x16.getField(Position.get(0,
 * 1)).setCurrentValue(0); sudoku16x16.getField(Position.get(1, 1)).setCurrentValue(6); sudoku16x16.getField(new
 * Position(2, 1)).setCurrentValue(7); sudoku16x16.getField(Position.get(3, 1)).setCurrentValue(1);
 * sudoku16x16.getField(Position.get(4, 1)).setCurrentValue(5); sudoku16x16.getField(Position.get(5,
 * 1)).setCurrentValue(12); sudoku16x16.getField(Position.get(6, 1)).setCurrentValue(3); sudoku16x16.getField(new
 * Position(7, 1)).setCurrentValue(13); sudoku16x16.getField(Position.get(8, 1)).setCurrentValue(10);
 * sudoku16x16.getField(Position.get(9, 1)).setCurrentValue(15); sudoku16x16.getField(Position.get(10,
 * 1)).setCurrentValue(8); sudoku16x16.getField(Position.get(11, 1)).setCurrentValue(14); sudoku16x16.getField(new
 * Position(12, 1)).setCurrentValue(11); sudoku16x16.getField(Position.get(13, 1)).setCurrentValue(2);
 * sudoku16x16.getField(Position.get(14, 1)).setCurrentValue(9); sudoku16x16.getField(Position.get(15,
 * 1)).setCurrentValue(4); sudoku16x16.getField(Position.get(0, 2)).setCurrentValue(0); sudoku16x16.getField(new
 * Position(1, 2)).setCurrentValue(6); sudoku16x16.getField(Position.get(2, 2)).setCurrentValue(7);
 * sudoku16x16.getField(Position.get(3, 2)).setCurrentValue(1); sudoku16x16.getField(Position.get(4,
 * 2)).setCurrentValue(5); sudoku16x16.getField(Position.get(5, 2)).setCurrentValue(12); sudoku16x16.getField(new
 * Position(6, 2)).setCurrentValue(3); sudoku16x16.getField(Position.get(7, 2)).setCurrentValue(13);
 * sudoku16x16.getField(Position.get(8, 2)).setCurrentValue(10); sudoku16x16.getField(Position.get(9,
 * 2)).setCurrentValue(15); sudoku16x16.getField(Position.get(10, 2)).setCurrentValue(8); sudoku16x16.getField(new
 * Position(11, 2)).setCurrentValue(14); sudoku16x16.getField(Position.get(12, 2)).setCurrentValue(11);
 * sudoku16x16.getField(Position.get(13, 2)).setCurrentValue(2); sudoku16x16.getField(Position.get(14,
 * 2)).setCurrentValue(9); sudoku16x16.getField(Position.get(15, 2)).setCurrentValue(4); sudoku16x16.getField(new
 * Position(0, 3)).setCurrentValue(0); sudoku16x16.getField(Position.get(1, 3)).setCurrentValue(6);
 * sudoku16x16.getField(Position.get(2, 3)).setCurrentValue(7); sudoku16x16.getField(Position.get(3,
 * 3)).setCurrentValue(1); sudoku16x16.getField(Position.get(4, 3)).setCurrentValue(5); sudoku16x16.getField(new
 * Position(5, 3)).setCurrentValue(12); sudoku16x16.getField(Position.get(6, 3)).setCurrentValue(3);
 * sudoku16x16.getField(Position.get(7, 3)).setCurrentValue(13); sudoku16x16.getField(Position.get(8,
 * 3)).setCurrentValue(10); sudoku16x16.getField(Position.get(9, 3)).setCurrentValue(15); sudoku16x16.getField(new
 * Position(10, 3)).setCurrentValue(8); sudoku16x16.getField(Position.get(11, 3)).setCurrentValue(14);
 * sudoku16x16.getField(Position.get(12, 3)).setCurrentValue(11); sudoku16x16.getField(Position.get(13,
 * 3)).setCurrentValue(2); sudoku16x16.getField(Position.get(14, 3)).setCurrentValue(9); sudoku16x16.getField(new
 * Position(15, 3)).setCurrentValue(4); sudoku16x16.getField(Position.get(0, 4)).setCurrentValue(0);
 * sudoku16x16.getField(Position.get(1, 4)).setCurrentValue(6); sudoku16x16.getField(Position.get(2,
 * 4)).setCurrentValue(7); sudoku16x16.getField(Position.get(3, 4)).setCurrentValue(1); sudoku16x16.getField(new
 * Position(4, 4)).setCurrentValue(5); sudoku16x16.getField(Position.get(5, 4)).setCurrentValue(12);
 * sudoku16x16.getField(Position.get(6, 4)).setCurrentValue(3); sudoku16x16.getField(Position.get(7,
 * 4)).setCurrentValue(13); sudoku16x16.getField(Position.get(8, 4)).setCurrentValue(10); sudoku16x16.getField(new
 * Position(9, 4)).setCurrentValue(15); sudoku16x16.getField(Position.get(10, 4)).setCurrentValue(8);
 * sudoku16x16.getField(Position.get(11, 4)).setCurrentValue(14); sudoku16x16.getField(Position.get(12,
 * 4)).setCurrentValue(11); sudoku16x16.getField(Position.get(13, 4)).setCurrentValue(2); sudoku16x16.getField(new
 * Position(14, 4)).setCurrentValue(9); sudoku16x16.getField(Position.get(15, 4)).setCurrentValue(4);
 * sudoku16x16.getField(Position.get(0, 5)).setCurrentValue(0); sudoku16x16.getField(Position.get(1,
 * 5)).setCurrentValue(6); sudoku16x16.getField(Position.get(2, 5)).setCurrentValue(7); sudoku16x16.getField(new
 * Position(3, 5)).setCurrentValue(1); sudoku16x16.getField(Position.get(4, 5)).setCurrentValue(5);
 * sudoku16x16.getField(Position.get(5, 5)).setCurrentValue(12); sudoku16x16.getField(Position.get(6,
 * 5)).setCurrentValue(3); sudoku16x16.getField(Position.get(7, 5)).setCurrentValue(13); sudoku16x16.getField(new
 * Position(8, 5)).setCurrentValue(10); sudoku16x16.getField(Position.get(9, 5)).setCurrentValue(15);
 * sudoku16x16.getField(Position.get(10, 5)).setCurrentValue(8); sudoku16x16.getField(Position.get(11,
 * 5)).setCurrentValue(14); sudoku16x16.getField(Position.get(12, 5)).setCurrentValue(11); sudoku16x16.getField(new
 * Position(13, 5)).setCurrentValue(2); sudoku16x16.getField(Position.get(14, 5)).setCurrentValue(9);
 * sudoku16x16.getField(Position.get(15, 5)).setCurrentValue(4); sudoku16x16.getField(Position.get(0,
 * 6)).setCurrentValue(0); sudoku16x16.getField(Position.get(1, 6)).setCurrentValue(6); sudoku16x16.getField(new
 * Position(2, 6)).setCurrentValue(7); sudoku16x16.getField(Position.get(3, 6)).setCurrentValue(1);
 * sudoku16x16.getField(Position.get(4, 6)).setCurrentValue(5); sudoku16x16.getField(Position.get(5,
 * 6)).setCurrentValue(12); sudoku16x16.getField(Position.get(6, 6)).setCurrentValue(3); sudoku16x16.getField(new
 * Position(7, 6)).setCurrentValue(13); sudoku16x16.getField(Position.get(8, 6)).setCurrentValue(10);
 * sudoku16x16.getField(Position.get(9, 6)).setCurrentValue(15); sudoku16x16.getField(Position.get(10,
 * 6)).setCurrentValue(8); sudoku16x16.getField(Position.get(11, 6)).setCurrentValue(14); sudoku16x16.getField(new
 * Position(12, 6)).setCurrentValue(11); sudoku16x16.getField(Position.get(13, 6)).setCurrentValue(2);
 * sudoku16x16.getField(Position.get(14, 6)).setCurrentValue(9); sudoku16x16.getField(Position.get(15,
 * 6)).setCurrentValue(4); sudoku16x16.getField(Position.get(0, 7)).setCurrentValue(0); sudoku16x16.getField(new
 * Position(1, 7)).setCurrentValue(6); sudoku16x16.getField(Position.get(2, 7)).setCurrentValue(7);
 * sudoku16x16.getField(Position.get(3, 7)).setCurrentValue(1); sudoku16x16.getField(Position.get(4,
 * 7)).setCurrentValue(5); sudoku16x16.getField(Position.get(5, 7)).setCurrentValue(12); sudoku16x16.getField(new
 * Position(6, 7)).setCurrentValue(3); sudoku16x16.getField(Position.get(7, 7)).setCurrentValue(13);
 * sudoku16x16.getField(Position.get(8, 7)).setCurrentValue(10); sudoku16x16.getField(Position.get(9,
 * 7)).setCurrentValue(15); sudoku16x16.getField(Position.get(10, 7)).setCurrentValue(8); sudoku16x16.getField(new
 * Position(11, 7)).setCurrentValue(14); sudoku16x16.getField(Position.get(12, 7)).setCurrentValue(11);
 * sudoku16x16.getField(Position.get(13, 7)).setCurrentValue(2); sudoku16x16.getField(Position.get(14,
 * 7)).setCurrentValue(9); sudoku16x16.getField(Position.get(15, 7)).setCurrentValue(4); sudoku16x16.getField(new
 * Position(0, 8)).setCurrentValue(0); sudoku16x16.getField(Position.get(1, 8)).setCurrentValue(6);
 * sudoku16x16.getField(Position.get(2, 8)).setCurrentValue(7); sudoku16x16.getField(Position.get(3,
 * 8)).setCurrentValue(1); sudoku16x16.getField(Position.get(4, 8)).setCurrentValue(5); sudoku16x16.getField(new
 * Position(5, 8)).setCurrentValue(12); sudoku16x16.getField(Position.get(6, 8)).setCurrentValue(3);
 * sudoku16x16.getField(Position.get(7, 8)).setCurrentValue(13); sudoku16x16.getField(Position.get(8,
 * 8)).setCurrentValue(10); sudoku16x16.getField(Position.get(9, 8)).setCurrentValue(15); sudoku16x16.getField(new
 * Position(10, 8)).setCurrentValue(8); sudoku16x16.getField(Position.get(11, 8)).setCurrentValue(14);
 * sudoku16x16.getField(Position.get(12, 8)).setCurrentValue(11); sudoku16x16.getField(Position.get(13,
 * 8)).setCurrentValue(2); sudoku16x16.getField(Position.get(14, 8)).setCurrentValue(9); sudoku16x16.getField(new
 * Position(15, 8)).setCurrentValue(4); sudoku16x16.getField(Position.get(0, 9)).setCurrentValue(0);
 * sudoku16x16.getField(Position.get(1, 9)).setCurrentValue(6); sudoku16x16.getField(Position.get(2,
 * 9)).setCurrentValue(7); sudoku16x16.getField(Position.get(3, 9)).setCurrentValue(1); sudoku16x16.getField(new
 * Position(4, 9)).setCurrentValue(5); sudoku16x16.getField(Position.get(5, 9)).setCurrentValue(12);
 * sudoku16x16.getField(Position.get(6, 9)).setCurrentValue(3); sudoku16x16.getField(Position.get(7,
 * 9)).setCurrentValue(13); sudoku16x16.getField(Position.get(8, 9)).setCurrentValue(10); sudoku16x16.getField(new
 * Position(9, 9)).setCurrentValue(15); sudoku16x16.getField(Position.get(10, 9)).setCurrentValue(8);
 * sudoku16x16.getField(Position.get(11, 9)).setCurrentValue(14); sudoku16x16.getField(Position.get(12,
 * 9)).setCurrentValue(11); sudoku16x16.getField(Position.get(13, 9)).setCurrentValue(2); sudoku16x16.getField(new
 * Position(14, 9)).setCurrentValue(9); sudoku16x16.getField(Position.get(15, 9)).setCurrentValue(4);
 * sudoku16x16.getField(Position.get(0, 10)).setCurrentValue(0); sudoku16x16.getField(Position.get(1,
 * 10)).setCurrentValue(6); sudoku16x16.getField(Position.get(2, 10)).setCurrentValue(7); sudoku16x16.getField(new
 * Position(3, 10)).setCurrentValue(1); sudoku16x16.getField(Position.get(4, 10)).setCurrentValue(5);
 * sudoku16x16.getField(Position.get(5, 10)).setCurrentValue(12); sudoku16x16.getField(Position.get(6,
 * 10)).setCurrentValue(3); sudoku16x16.getField(Position.get(7, 10)).setCurrentValue(13); sudoku16x16.getField(new
 * Position(8, 10)).setCurrentValue(10); sudoku16x16.getField(Position.get(9, 10)).setCurrentValue(15);
 * sudoku16x16.getField(Position.get(10, 10)).setCurrentValue(8); sudoku16x16.getField(Position.get(11,
 * 10)).setCurrentValue(14); sudoku16x16.getField(Position.get(12, 10)).setCurrentValue(11); sudoku16x16.getField(new
 * Position(13, 10)).setCurrentValue(2); sudoku16x16.getField(Position.get(14, 10)).setCurrentValue(9);
 * sudoku16x16.getField(Position.get(15, 10)).setCurrentValue(4); sudoku16x16.getField(Position.get(0,
 * 11)).setCurrentValue(0); sudoku16x16.getField(Position.get(1, 11)).setCurrentValue(6); sudoku16x16.getField(new
 * Position(2, 11)).setCurrentValue(7); sudoku16x16.getField(Position.get(3, 11)).setCurrentValue(1);
 * sudoku16x16.getField(Position.get(4, 11)).setCurrentValue(5); sudoku16x16.getField(Position.get(5,
 * 11)).setCurrentValue(12); sudoku16x16.getField(Position.get(6, 11)).setCurrentValue(3); sudoku16x16.getField(new
 * Position(7, 11)).setCurrentValue(13); sudoku16x16.getField(Position.get(8, 11)).setCurrentValue(10);
 * sudoku16x16.getField(Position.get(9, 11)).setCurrentValue(15); sudoku16x16.getField(Position.get(10,
 * 11)).setCurrentValue(8); sudoku16x16.getField(Position.get(11, 11)).setCurrentValue(14); sudoku16x16.getField(new
 * Position(12, 11)).setCurrentValue(11); sudoku16x16.getField(Position.get(13, 11)).setCurrentValue(2);
 * sudoku16x16.getField(Position.get(14, 11)).setCurrentValue(9); sudoku16x16.getField(Position.get(15,
 * 11)).setCurrentValue(4); sudoku16x16.getField(Position.get(0, 12)).setCurrentValue(0); sudoku16x16.getField(new
 * Position(1, 12)).setCurrentValue(6); sudoku16x16.getField(Position.get(2, 12)).setCurrentValue(7);
 * sudoku16x16.getField(Position.get(3, 12)).setCurrentValue(1); sudoku16x16.getField(Position.get(4,
 * 12)).setCurrentValue(5); sudoku16x16.getField(Position.get(5, 12)).setCurrentValue(12); sudoku16x16.getField(new
 * Position(6, 12)).setCurrentValue(3); sudoku16x16.getField(Position.get(7, 12)).setCurrentValue(13);
 * sudoku16x16.getField(Position.get(8, 12)).setCurrentValue(10); sudoku16x16.getField(Position.get(9,
 * 12)).setCurrentValue(15); sudoku16x16.getField(Position.get(10, 12)).setCurrentValue(8); sudoku16x16.getField(new
 * Position(11, 12)).setCurrentValue(14); sudoku16x16.getField(Position.get(12, 12)).setCurrentValue(11);
 * sudoku16x16.getField(Position.get(13, 12)).setCurrentValue(2); sudoku16x16.getField(Position.get(14,
 * 12)).setCurrentValue(9); sudoku16x16.getField(Position.get(15, 12)).setCurrentValue(4); sudoku16x16.getField(new
 * Position(0, 13)).setCurrentValue(0); sudoku16x16.getField(Position.get(1, 13)).setCurrentValue(6);
 * sudoku16x16.getField(Position.get(2, 13)).setCurrentValue(7); sudoku16x16.getField(Position.get(3,
 * 13)).setCurrentValue(1); sudoku16x16.getField(Position.get(4, 13)).setCurrentValue(5); sudoku16x16.getField(new
 * Position(5, 13)).setCurrentValue(12); sudoku16x16.getField(Position.get(6, 13)).setCurrentValue(3);
 * sudoku16x16.getField(Position.get(7, 13)).setCurrentValue(13); sudoku16x16.getField(Position.get(8,
 * 13)).setCurrentValue(10); sudoku16x16.getField(Position.get(9, 13)).setCurrentValue(15); sudoku16x16.getField(new
 * Position(10, 13)).setCurrentValue(8); sudoku16x16.getField(Position.get(11, 13)).setCurrentValue(14);
 * sudoku16x16.getField(Position.get(12, 13)).setCurrentValue(11); sudoku16x16.getField(Position.get(13,
 * 13)).setCurrentValue(2); sudoku16x16.getField(Position.get(14, 13)).setCurrentValue(9); sudoku16x16.getField(new
 * Position(15, 13)).setCurrentValue(4); sudoku16x16.getField(Position.get(0, 14)).setCurrentValue(0);
 * sudoku16x16.getField(Position.get(1, 14)).setCurrentValue(6); sudoku16x16.getField(Position.get(2,
 * 14)).setCurrentValue(7); sudoku16x16.getField(Position.get(3, 14)).setCurrentValue(1); sudoku16x16.getField(new
 * Position(4, 14)).setCurrentValue(5); sudoku16x16.getField(Position.get(5, 14)).setCurrentValue(12);
 * sudoku16x16.getField(Position.get(6, 14)).setCurrentValue(3); sudoku16x16.getField(Position.get(7,
 * 14)).setCurrentValue(13); sudoku16x16.getField(Position.get(8, 14)).setCurrentValue(10); sudoku16x16.getField(new
 * Position(9, 14)).setCurrentValue(15); sudoku16x16.getField(Position.get(10, 14)).setCurrentValue(8);
 * sudoku16x16.getField(Position.get(11, 14)).setCurrentValue(14); sudoku16x16.getField(Position.get(12,
 * 14)).setCurrentValue(11); sudoku16x16.getField(Position.get(13, 14)).setCurrentValue(2); sudoku16x16.getField(new
 * Position(14, 14)).setCurrentValue(9); sudoku16x16.getField(Position.get(15, 14)).setCurrentValue(4);
 * sudoku16x16.getField(Position.get(0, 15)).setCurrentValue(0); sudoku16x16.getField(Position.get(1,
 * 15)).setCurrentValue(6); sudoku16x16.getField(Position.get(2, 15)).setCurrentValue(7); sudoku16x16.getField(new
 * Position(3, 15)).setCurrentValue(1); sudoku16x16.getField(Position.get(4, 15)).setCurrentValue(5);
 * sudoku16x16.getField(Position.get(5, 15)).setCurrentValue(12); sudoku16x16.getField(Position.get(6,
 * 15)).setCurrentValue(3); sudoku16x16.getField(Position.get(7, 15)).setCurrentValue(13); sudoku16x16.getField(new
 * Position(8, 15)).setCurrentValue(10); sudoku16x16.getField(Position.get(9, 15)).setCurrentValue(15);
 * sudoku16x16.getField(Position.get(10, 15)).setCurrentValue(8); sudoku16x16.getField(Position.get(11,
 * 15)).setCurrentValue(14); sudoku16x16.getField(Position.get(12, 15)).setCurrentValue(11); sudoku16x16.getField(new
 * Position(13, 15)).setCurrentValue(2); sudoku16x16.getField(Position.get(14, 15)).setCurrentValue(9);
 * sudoku16x16.getField(Position.get(15, 15)).setCurrentValue(4);
 */
    }
}
