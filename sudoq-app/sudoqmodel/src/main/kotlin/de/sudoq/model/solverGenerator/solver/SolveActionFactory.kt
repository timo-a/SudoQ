package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.sudoku.CellWithOptionalSolution

class SolveActionFactory {
    fun createAction(value: Int, cell: CellWithOptionalSolution): Action {
        return SolveAction(value - cell.currentValue, cell)
    }
}
