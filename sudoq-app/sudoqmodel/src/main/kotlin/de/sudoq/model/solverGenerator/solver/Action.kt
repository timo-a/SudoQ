package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.sudoku.CellWithOptionalSolution

sealed class Action(var diff: Int, val cell: CellWithOptionalSolution) {

    abstract val xmlAttributeName: String

    abstract fun execute()

    abstract fun undo()

    abstract val cellId: Int

    abstract fun inverse(a: Action): Boolean
}
