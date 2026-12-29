package de.sudoq.model.sudoku

import org.amshove.kluent.invoking
import org.amshove.kluent.`should be`
import org.amshove.kluent.`should be equal to`
import org.amshove.kluent.`should be false`
import org.amshove.kluent.`should be true`
import org.amshove.kluent.`should not be`
import org.amshove.kluent.`should not be equal to`
import org.amshove.kluent.`should throw`
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class CellWithOptionalSolutionTest {

    @Test
    fun `initialization with optional solution`() {
        val cell = CellWithOptionalSolution(true, 5, 1, 9)
        cell.id `should be equal to` 1
        cell.solution `should be equal to` 5
        cell.numberOfValues `should be equal to` 9
        cell.isEditable.`should be true`()
        cell.currentValue `should be` CellWithOptionalSolution.EMPTYVAL
    }

    @Test
    fun `initialization with default constructor`() {
        val cell = CellWithOptionalSolution(2, 9)
        cell.id `should be equal to` 2
        cell.solution `should be equal to` CellWithOptionalSolution.EMPTYVAL
        cell.numberOfValues `should be equal to` 9
        cell.isEditable.`should be true`()
        cell.currentValue `should be` CellWithOptionalSolution.EMPTYVAL
    }

    @Test
    fun `initialization with invalid solution throws exception`() {
        invoking { CellWithOptionalSolution(true, -2, 0, 9) } `should throw` IllegalArgumentException::class
    }

    @Nested
    inner class SettingValue {

        @Test
        fun `setting valid value on editable cell succeeds`() {
            val cell = CellWithOptionalSolution(true, 5, 0, 9)
            cell.currentValue = 5
            cell.currentValue `should be equal to` 5
        }

        @Test
        fun `setting value on non-editable cell throws IllegalStateException`() {
            val cell = CellWithOptionalSolution(false, 5, 0, 9)
            invoking { cell.currentValue = 3 } `should throw` IllegalStateException::class
        }

        @ParameterizedTest
        @ValueSource(ints = [-2, -3, 9, 10])
        fun `setting out of range value throws IllegalArgumentException`(value: Int) {
            val cell = CellWithOptionalSolution(true, 5, 0, 9)
            invoking { cell.currentValue = value } `should throw` IllegalArgumentException::class
        }

        @Test
        fun `setCurrentValueBypassEditableCheck on non-editable cell does nothing`() {
            val cell = CellWithOptionalSolution(false, 5, 0, 9)
            val initial = cell.currentValue
            cell.setCurrentValueBypassEditableCheck(3)
            cell.currentValue `should be equal to` initial
        }

        @Test
        fun `setCurrentValueBypassEditableCheck sets value on editable cell`() {
            val cell = CellWithOptionalSolution(true, 5, 0, 9)
            cell.setCurrentValueBypassEditableCheck(3)
            cell.currentValue `should be equal to` 3
        }
    }

    @Test
    fun `clearCurrentValue resets current value to empty`() {
        val cell = CellWithOptionalSolution(true, 5, 0, 9)
        cell.currentValue = 4
        cell.currentValue `should be equal to` 4
        cell.clearCurrentValue()
        cell.currentValue `should be` CellWithOptionalSolution.EMPTYVAL
        cell.isNotSolved.`should be true`()
    }

    @Test
    fun `isCompletelyEmpty checks solution and notes`() {
        val cell = CellWithOptionalSolution(true, 5, 0, 9)
        cell.isCompletelyEmpty.`should be true`()

        cell.currentValue = 3
        cell.isCompletelyEmpty.`should be false`()

        cell.clearCurrentValue()
        cell.isCompletelyEmpty.`should be true`()

        cell.toggleNote(2)
        cell.isCompletelyEmpty.`should be false`()

        cell.toggleNote(2)
        cell.isCompletelyEmpty.`should be true`()
    }

    @Test
    fun `note management and isNoteSet`() {
        val cell = CellWithOptionalSolution(true, 5, 0, 9)
        cell.isNoteSet(3).`should be false`()

        cell.toggleNote(3)
        cell.isNoteSet(3).`should be true`()

        cell.toggleNote(3)
        cell.isNoteSet(3).`should be false`()

        // Negative note values should be ignored
        cell.toggleNote(-1)
        cell.isNoteSet(-1).`should be false`()
    }

    @Test
    fun `isSolvedCorrect behavior`() {
        val cell = CellWithOptionalSolution(true, 5, 0, 9)
        cell.isSolvedCorrect.`should be false`()

        cell.currentValue = 3
        cell.isSolvedCorrect.`should be false`()

        cell.currentValue = 5
        cell.isSolvedCorrect.`should be true`()

        cell.clearCurrentValue()
        cell.isSolvedCorrect.`should be false`()
    }

    @Test
    fun `isNotWrong behavior`() {
        val cell = CellWithOptionalSolution(true, 5, 0, 9)
        cell.isNotWrong.`should be true`() // empty is not wrong

        cell.currentValue = 5
        cell.isNotWrong.`should be true`() // correct solution is not wrong

        cell.currentValue = 3
        cell.isNotWrong.`should be false`() // incorrect value is wrong
    }

    @Test
    fun `equals and hashCode contract`() {
        val cell1 = CellWithOptionalSolution(true, 5, 0, 9)
        val cell2 = CellWithOptionalSolution(true, 5, 0, 9)
        val cellDiffId = CellWithOptionalSolution(true, 5, 1, 9)

        cell1 `should be equal to` cell2
        cell1.hashCode() `should be equal to` cell2.hashCode()

        cell1 `should not be equal to` cellDiffId
        cell1 `should not be` null
        cell1 `should not be equal to` "some string"
    }
}
