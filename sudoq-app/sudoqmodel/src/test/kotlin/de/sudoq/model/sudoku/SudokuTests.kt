package de.sudoq.model.sudoku

import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SudokuLoadingService
import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests
import org.amshove.kluent.invoking
import org.amshove.kluent.`should be`
import org.amshove.kluent.`should be equal to`
import org.amshove.kluent.`should be false`
import org.amshove.kluent.`should be true`
import org.amshove.kluent.`should not be equal to`
import org.amshove.kluent.`should not be null`
import org.amshove.kluent.shouldNotThrow
import org.junit.jupiter.api.Test
import java.nio.file.Paths

class SudokuTests {

    private val sudokuLoadingService = SudokuLoadingService()
    val sudokuType99: SudokuType = SudokuTypeRepo4Tests().read(SudokuTypes.standard9x9.ordinal)

    @Test
    fun initializeStandardSudoku() {
        val sudoku = loadEmptySudoku()

        sudoku.sudokuType.numberOfSymbols `should be equal to` sudokuType99.numberOfSymbols
        sudoku.isFinished.`should be false`()

        for (pos in sudokuType99.validPositions)
            invoking { sudoku.getCell(pos) }.shouldNotThrow(IllegalArgumentException::class)

        for (f in sudoku)
            f.`should not be null`()

        sudoku.transformCount.`should be`(0)
        sudoku.id.`should be`(1)

        sudoku.increaseTransformCount()

        sudoku.transformCount.`should be`(1)
    }

    @Test
    fun initializeWithoutSolutions() {
        val sudoku = loadEmptySudoku()

        sudoku.sudokuType.numberOfSymbols.`should be equal to`(sudokuType99.numberOfSymbols)
        sudoku.isFinished.`should be false`()

        for (pos in sudokuType99.validPositions)
            invoking { sudoku.getCell(pos) }.shouldNotThrow(IllegalArgumentException::class)

        for (f in sudoku)
            f.`should not be null`()

        sudoku.transformCount.`should be`(0)
        sudoku.id.`should be`(1)

        sudoku.increaseTransformCount()

        sudoku.transformCount.`should be`(1)

    }

    @Test
    fun initializeWithoutSetValues() {
        val solutions = PositionMap.Builder<Int>(Position[9, 9])
            .from(sudokuType99.validPositions)
            { _ -> 0 }
        val sudoku = Sudoku(sudokuType99, solutions, setOf())
        sudoku.sudokuType.`should be`(sudokuType99)
        sudoku.isFinished.`should be false`()

        for (pos in sudokuType99.validPositions)
            invoking { sudoku.getCell(pos) }.shouldNotThrow(IllegalArgumentException::class)

        sudoku.transformCount.`should be`(0)
        sudoku.id.`should be`(0)

        sudoku.increaseTransformCount()

        sudoku.transformCount.`should be`(1)

    }

    @Test
    fun getCell() {
        val sudoku = loadEmptySudoku()
        val p12 = Position[1, 2]
        sudoku.hasCell(Position[9, 10]) `should be` false //because out of board

        val f = sudoku.getCell(p12)
        f.currentValue = 6
        sudoku.getCell(p12).currentValue.`should be`(6)
    }

    @Test
    fun complexity() {
        val sudoku = sudokuLoadingService.readSudoku(Paths.get("persistence/sudoku/9_empty_1.pretty"), Complexity.arbitrary)
        sudoku.complexity `should be` Complexity.arbitrary

    }

    @Test//TODO no chance to fail...
    fun iterator() {
        val su = loadEmptySudoku()
        su.getCell(Position[0, 0]).currentValue = 5
        su.getCell(Position[1, 4]).currentValue = 4
        val i = su.iterator()
        var aThere = false
        var bThere = false
        var f: Cell
        while (i.hasNext()) {
            f = i.next()
            if (f.currentValue == 5 && !aThere) aThere = true
            if (f.currentValue == 4 && !bThere) bThere = true
        }
    }

    @Test
    fun initializeSudokuWithValues() {
        val map = PositionMap.Builder<Int>(Position[9, 9]).from(sudokuType99.validPositions) {
            pos -> pos.x + 1}
        val setValues = sudokuType99.validPositions.filter { pos -> pos.x != pos.y }.toSet()
        val sudoku = Sudoku(sudokuType99, map, setValues)
        var cell: Cell
        for (pos in sudokuType99.validPositions) {
            cell = sudoku.getCell(pos)
            if (pos.x == pos.y) {
                cell.isEditable.`should be true`()
            } else {
                cell.isEditable.`should be false`()
            }
        }
    }

    @Test
    fun notEquals() {
        val s1 = sudokuLoadingService.readSudoku(Paths.get("persistence/sudoku/9_empty_1.pretty"), Complexity.easy)
        var s2 = sudokuLoadingService.readSudoku(Paths.get("persistence/sudoku/16_empty_1.pretty"), Complexity.arbitrary)
        s1.`should not be equal to`(s2)
        s1.`should not be null`()

        s2 = loadEmptySudoku()
        s1.`should not be equal to`(s2)
        val typeSamurai = SudokuTypeRepo4Tests().read(SudokuTypes.samurai.ordinal)
        val sbSamurai = SudokuBuilderLegacy(SudokuTypes.samurai, SudokuTypeRepo4Tests())
        typeSamurai.validPositions.forEach { sbSamurai.addSolution(it, 0) }
        val s3 = sbSamurai.build()
        s3.`should not be equal to`(s1)
    }

    private fun loadEmptySudoku(): Sudoku = sudokuLoadingService.readSudoku(
        Paths.get("persistence/sudoku/9_empty_1.pretty"),
        Complexity.medium
    )

    @Test
    fun hasErrors() {
        val sudokuType = sudokuType99
        val solutions = PositionMap.Builder<Int>(Position[9, 9])
            .from(sudokuType.validPositions)
            { _ -> 0 }
        val sudoku = Sudoku(sudokuType, solutions, setOf())
        sudoku.getCell(Position[0, 0]).currentValue = 1
        sudoku.hasErrors().`should be true`()
    }

    @Test
    fun cellModification() {
        val s = loadEmptySudoku()
        val f = Cell(true, 1, 1000, 9)
        s.setCell(f, Position[4, 4])
        s.getCell(Position[4, 4]).`should be`(f)
        s.getPosition(f.id).`should be equal to`(Position[4, 4])
    }


    @Test
    fun toString44() {
        val sudoku = sudokuLoadingService.readSudoku(Paths.get("persistence/sudoku/4_empty_1.pretty"), Complexity.arbitrary)
        sudoku.getCell(Position[1, 1]).currentValue = 3
        sudoku.cells.remove(Position[1, 2])
        sudoku.toString().`should be equal to`(
            """
            x x x x
            x 3 x x
            x   x x
            x x x x
            """.trimIndent(),
        )
    }

    @Test
    fun toString99() {
        val sudoku = sudokuLoadingService.readSudoku(Paths.get("persistence/sudoku/16_empty_1.pretty"), Complexity.arbitrary)
        sudoku.getCell(Position[1, 1]).currentValue = 12
        sudoku.toString().`should be equal to`(
            """
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx 12 xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx xx
            """.trimIndent(),
        )
    }
}
