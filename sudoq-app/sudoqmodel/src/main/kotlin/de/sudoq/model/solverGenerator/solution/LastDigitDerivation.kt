package de.sudoq.model.solverGenerator.solution

import de.sudoq.model.actionTree.Action
import de.sudoq.model.actionTree.SolveActionFactory
import de.sudoq.model.solvingAssistant.HintTypes
import de.sudoq.model.sudoku.AbstractSudokuWithCells
import de.sudoq.model.sudoku.Cell
import de.sudoq.model.sudoku.Constraint
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.Utils
import de.sudoq.model.sudoku.getGroupShape

class LastDigitDerivation(
    val constraint: Constraint,
    private val emptyPosition: Position,
    private val solution: Int
) : SolveDerivation(HintTypes.LastDigit) {

    val constraintShape: Utils.ConstraintShape
        get() = getGroupShape(constraint)

    override fun getActionList(sudoku: AbstractSudokuWithCells<Cell>): List<Action> {
        val af = SolveActionFactory()
        return listOf(af.createAction(solution, sudoku.getCell(emptyPosition)))
    }

    init {
        hasActionListCapability = true
    }
}